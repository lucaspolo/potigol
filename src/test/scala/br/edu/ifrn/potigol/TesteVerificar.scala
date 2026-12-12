package br.edu.ifrn.potigol

import java.io.{ ByteArrayOutputStream, StringReader }
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{ Files, Path }

class TesteVerificar extends munit.FunSuite {

  private val pasta = FunFixture[Path](
    _ => Files.createTempDirectory("verificar"),
    raiz => {
      raiz.toFile.listFiles.foreach(_.delete())
      Files.delete(raiz)
    })

  private case class Resultado(codigo: Int, saida: String, erros: String = "")

  private def verificar(argumentos: String*)(entrada: String = ""): Resultado = {
    val saida, erros = new ByteArrayOutputStream
    val codigo = Console.withOut(saida) {
      Console.withErr(erros) {
        Console.withIn(new StringReader(entrada)) { Verificador.executar(("--verificar" +: argumentos).toArray) }
      }
    }
    Resultado(codigo, saida.toString("UTF-8").trim, erros.toString("UTF-8").trim)
  }

  private def programa(texto: String): Resultado = verificar("-")(texto)

  test("programa certo não é executado") {
    assertEquals(programa("escreva \"executou\"\nx = 1 div 0"), Resultado(0, "Nenhum erro encontrado."))
  }

  test("programa vazio") {
    assertEquals(programa(""), Resultado(0, "Nenhum erro encontrado."))
  }

  test("mostra todos os erros de tipo, na ordem das linhas") {
    assertEquals(
      programa("escreva xis\na = 1\nescreva ipsilon\na := 2"),
      Resultado(1,
        """linha 1: Valor 'xis' não declarado.
          |linha 3: Valor 'ipsilon' não declarado.
          |linha 4: 'a' é um valor constante, não pode ser alterado.""".stripMargin))
  }

  test("o mesmo erro duas vezes na linha aparece uma vez") {
    assertEquals(programa("escreva xis + xis"), Resultado(1, "linha 1: Valor 'xis' não declarado."))
  }

  test("erro de sintaxe") {
    assertEquals(programa("a = 1\nse a > 0 então\n  escreva a"),
      Resultado(1, "linha 3: O programa terminou antes do esperado.\nSerá que falta um 'fim'?"))
  }

  pasta.test("lê o programa de um arquivo") { raiz =>
    val arquivo = raiz.resolve("a b.poti")
    Files.write(arquivo, "escreva maçã".getBytes(UTF_8))
    assertEquals(verificar(arquivo.toString)(), Resultado(1, "linha 1: Valor 'maçã' não declarado."))
  }

  pasta.test("linhas depois de um 'use' continuam sendo as do arquivo") { raiz =>
    val biblioteca = raiz.resolve("biblioteca.poti")
    Files.write(biblioteca, "dobro(x: Inteiro) = x * 2\n\ntriplo(x: Inteiro) = x * 3\n".getBytes(UTF_8))
    assertEquals(programa(s"""use "$biblioteca"\nescreva dobro(2)\nescreva xis"""),
      Resultado(1, "linha 3: Valor 'xis' não declarado."))
  }

  pasta.test("erro dentro do arquivo usado aparece na linha do 'use'") { raiz =>
    val biblioteca = raiz.resolve("biblioteca.poti")
    Files.write(biblioteca, "a = 1\nb = xis\n".getBytes(UTF_8))
    assertEquals(programa(s"""escreva 1\nuse "$biblioteca"\nescreva 2"""),
      Resultado(1, "linha 2: O arquivo usado aqui tem um erro.\nValor 'xis' não declarado."))
  }

  pasta.test("arquivo que não existe") { raiz =>
    val arquivo = raiz.resolve("nada.poti").toString
    assertEquals(verificar(arquivo)(), Resultado(2, "", s"Erro: Não consegui ler o arquivo $arquivo."))
  }

  for (
    (caso, codigo, esperado) <- List(
      ("sem erros", "escreva 1", """{"problemas": []}"""),
      ("erros de tipo", "escreva xis\nescreva ipsilon",
        """{"problemas": [{"linha": 1, "mensagem": "Valor 'xis' não declarado."}, """ +
          """{"linha": 2, "mensagem": "Valor 'ipsilon' não declarado."}]}"""),
      ("erro de sintaxe com a coluna", "a = 1\nb = (a + )",
        """{"problemas": [{"linha": 2, "coluna": 10, "mensagem": "Eu não esperava encontrar ')' aqui."}]}"""),
      ("símbolo desconhecido com aspas", "a = 1 \"",
        """{"problemas": [{"linha": 1, "coluna": 7, "mensagem": "Eu não reconheço o símbolo '\"'."}]}"""),
      ("fim do programa na coluna da última palavra", "se 1 > 0 então\n  escreva 1",
        """{"problemas": [{"linha": 2, "coluna": 11, "mensagem": "O programa terminou antes do esperado.""" +
          """\nSerá que falta um 'fim'?"}]}"""))
  ) test(s"--json: $caso") {
    val acentosEscapados = esperado.flatMap(c => if (c > '~') f"\\u${c.toInt}%04x" else c.toString)
    assertEquals(verificar("--json", "-")(codigo), Resultado(if (caso == "sem erros") 0 else 1, acentosEscapados))
  }

  test("sem arquivo mostra o uso") {
    val resultado = verificar()()
    assertEquals(resultado.codigo, 2)
    assert(resultado.erros.startsWith("Uso: potigol --verificar"), resultado.erros)
  }
}
