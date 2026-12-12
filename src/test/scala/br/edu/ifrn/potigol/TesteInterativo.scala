package br.edu.ifrn.potigol

import java.io.{ ByteArrayOutputStream, StringReader }
import java.nio.charset.StandardCharsets.{ ISO_8859_1, UTF_8 }
import java.nio.file.{ Files, Path }

class TesteInterativo extends munit.FunSuite {

  /** Digita as linhas e devolve o que apareceu depois da abertura, sem os convites para digitar. */
  private def digitar(linhas: String): String = {
    val saida = new ByteArrayOutputStream
    Potigolutil.eof = false
    Console.withOut(saida) {
      Console.withIn(new StringReader(linhas)) { Interativo.executar("teste", new DigitacaoSimples) }
    }
    saida.toString("UTF-8").linesIterator.drop(2).mkString("\n").replaceAll("potigol> | {7}\\| ", "").trim
  }

  for (
    (caso, linhas, esperado) <- List(
      ("mostra o valor de uma expressão", "1 + 2\n[1, 2]\n1 > 2\nnulo", "3\n[1, 2]\nfalso\nnulo"),
      ("instruções e declarações não mostram valor", "a = 1\nescreva a\npara i de 1 até 2 faça escreva i fim", "1\n1\n2"),
      ("valores e variáveis continuam nas próximas linhas", "a = 2\nvar b := 3\nb := b * a\nb", "6"),
      ("declarações múltiplas", "a, b = 5\nc, d = 1, 2\na + b + c + d", "13"),
      ("um nome pode ser declarado de novo", "a = 1\nf() = a\na = \"texto\"\na\nf()", "texto\n1"),
      ("nome reservado do Scala", "object = 3\nobject + 1", "4"),
      ("lista e mapa alterados por posição", "var m := Mapa((\"a\", 1))\nm[\"b\"] := 2\nm", "{a: 1, b: 2}"),
      ("função em várias linhas", "fat(n: Inteiro): Inteiro\n  se n <= 1 então 1\n  senão n * fat(n - 1) fim\nfim\nfat(5)", "120"),
      ("tipo em várias linhas", "tipo Pessoa\n  nome: Texto\n\n  idade: Inteiro\nfim\np = Pessoa(\"Ana\", 20)\np.nome", "Ana"),
      ("tipo abstrato e apelido de tipo",
        "tipo abstrato Forma\n  area(): Real\nfim\ntipo Lado = Real\ntipo Q: Forma\n  l: Lado\n  area() = l * l\nfim\nQ(2.0).area()", "4.0"),
      ("use continua valendo", "use \"scala.math\"\nhypot(3, 4)", "5.0"),
      ("o programa lê a mesma entrada", "n = leia_inteiro\n42\nn + 1", "43"),
      ("linha vazia e comentário", "\n# nada\n1", "1"),

      ("depois de um erro continua", "xis\n1 1 ?\n1 div 0\n1 + 1",
        "Valor 'xis' não declarado.\nEu não reconheço o símbolo '?'.\nDivisão por zero.\n2"),
      ("declaração que falha não apaga a anterior", "a = 1\na = 1 div 0\na", "Divisão por zero.\n1"),
      ("erro em várias linhas informa a linha", "se verdadeiro então\n  a = 1\n  escreva xis\nfim", "linha 3: Valor 'xis' não declarado."),
      ("erro de execução em várias linhas informa a linha", "se verdadeiro então\n  a = 0\n  escreva 1 div a\nfim",
        "linha 3: Divisão por zero."),
      ("erro dentro de função de outra entrada não informa a linha", "f(a: Inteiro)\n  b = 1 div a\n  b\nfim\nse verdadeiro então\n  f(0)\nfim",
        "Divisão por zero."),
      ("tipos da sessão aparecem só pelo nome", "tipo P\n  a: Inteiro\nfim\nP(1).b", "Valores do tipo 'P' não possuem o método 'b'."),
      ("recursão sem fim não derruba a sessão", "f(n: Inteiro): Inteiro = f(n + 1) + 1\nf(1)\n2",
        "Uma função chamou a si mesma vezes demais.\nSerá que falta o caso em que ela para?\n2"),

      ("duas linhas vazias cancelam", "se verdadeiro então\n\n\n1", "Cancelado.\n1"),
      (":sair termina", "1\n:sair\n2", "1"),
      ("comando desconhecido", ":xis", "Não conheço o comando ':xis'. Digite :ajuda para ver os comandos."),
      ("entrada que termina no meio", "se verdadeiro então", "O programa terminou antes do esperado.\nSerá que falta um 'fim'?"))
  ) test(caso) {
    assertEquals(digitar(linhas), esperado)
  }

  test("aviso dentro de um tipo usado só em outra entrada informa a linha do tipo") {
    val avisos = new ByteArrayOutputStream
    Console.withErr(avisos) { digitar("tipo T\n  a: Inteiro\n  mais()\n    b = a + 1\n    b\n  fim\nfim\nT(2147483647).mais()") }
    assert(avisos.toString("UTF-8").startsWith("Aviso na linha 4: 2147483647 + 1 "), avisos.toString("UTF-8"))
  }

  test(":ajuda mostra os comandos") {
    val saida = digitar(":ajuda")
    assert(saida.contains(":sair"), saida)
  }

  private val arquivo = FunFixture[Path](_ => Files.createTempFile("biblioteca", ".poti"), Files.delete(_))

  arquivo.test("use de um arquivo traz as declarações dele") { biblioteca =>
    Files.write(biblioteca, "dobro(x: Inteiro) = x * 2\nlimite = 10\n".getBytes(UTF_8))
    assertEquals(digitar(s"""use "$biblioteca"\ndobro(limite)"""), "20")
  }

  arquivo.test("use de um arquivo que não dá para ler") { biblioteca =>
    Files.write(biblioteca, "a = \"ção\"".getBytes(ISO_8859_1))
    assertEquals(digitar(s"""use "$biblioteca"\n1"""), "Não consegui ler o arquivo indicado no 'use'.\n1")
  }
}
