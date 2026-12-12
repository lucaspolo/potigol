package br.edu.ifrn.potigol

import java.io.{ ByteArrayOutputStream, InputStream }
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.attribute.PosixFilePermissions
import java.nio.file.{ Files, Path }

import scala.jdk.CollectionConverters._

import org.jline.terminal.impl.ExternalTerminal

class TesteDigitacao extends munit.FunSuite {

  private val CONVITE = "potigol> "
  private val CIMA = "\u001bOA"
  private val ESQUERDA = "\u001bOD"
  private val APAGAR = "\u007f"
  private val CTRL_C = "\u0003"
  private val CTRL_D = "\u0004"

  /** Uma pergunta do programa, e não o mesmo texto na instrução digitada: a JLine liga este modo antes de perguntar. */
  private def pergunta(texto: String) = s"\u001b[?2004h$texto"

  private val pasta = FunFixture[Path](
    _ => Files.createTempDirectory("digitacao"),
    raiz => {
      raiz.toFile.listFiles.foreach(_.delete())
      Files.delete(raiz)
    })

  /** Envia cada grupo de teclas só depois que o texto esperado aparece na tela, como faria uma pessoa. */
  private class Pessoa(tela: ByteArrayOutputStream, passos: List[(String, String)]) extends InputStream {
    private var restantes = passos
    private var teclas = Array.emptyByteArray
    private var vistos = 0
    @volatile var naoApareceu: Option[String] = None

    override def read(): Int = {
      if (teclas.isEmpty) restantes match {
        case (esperado, proximas) :: outros =>
          aguarde(esperado)
          teclas = proximas.getBytes(UTF_8)
          restantes = outros
        // Uma entrada que termina fecha o terminal antes de as últimas teclas serem usadas
        case Nil => Thread.sleep(Long.MaxValue)
      }
      val tecla = teclas.head
      teclas = teclas.tail
      tecla & 0xff
    }

    override def read(destino: Array[Byte], inicio: Int, tamanho: Int): Int = {
      destino(inicio) = read().toByte
      1
    }

    private def aguarde(esperado: String): Unit = {
      val limite = System.nanoTime + 5_000_000_000L
      def posicao = tela.toString(UTF_8).indexOf(esperado, vistos)
      while (posicao < 0 && System.nanoTime < limite) Thread.sleep(5)
      // Segue digitando para a sessão terminar, e 'conversar' falha no fim
      if (posicao < 0) naoApareceu = naoApareceu.orElse(Some(esperado))
      else vistos = posicao + esperado.length
    }
  }

  /** Devolve o que o programa escreveu, sem o que foi digitado nem os convites. */
  private def conversar(historico: Path)(passos: (String, String)*): String = {
    val tela, saida = new ByteArrayOutputStream
    val pessoa = new Pessoa(tela, passos.toList :+ (CONVITE -> CTRL_D))
    val terminal = new ExternalTerminal("teste", "xterm", pessoa, tela, UTF_8)
    try Console.withOut(saida) {
      val digitacao = new DigitacaoNoTerminal(terminal, historico)
      digitacao.usando { Interativo.executar("teste", digitacao) }
    } finally terminal.close()
    assertEquals(pessoa.naoApareceu, None, tela.toString(UTF_8))
    saida.toString(UTF_8).linesIterator.drop(2).mkString("\n").trim
  }

  /** Digita uma linha em cada convite. */
  private def digitar(raiz: Path)(linhas: String*): String =
    conversar(raiz.resolve("historico"))(linhas.map(linha => CONVITE -> s"$linha\r"): _*)

  private val funcao = List(CONVITE -> "dobro(n: Inteiro)\r", "| " -> "  n * 2\r", "| " -> "fim\r")

  pasta.test("seta para cima traz a instrução anterior para ser editada") { raiz =>
    assertEquals(digitar(raiz)("1 + 1", CIMA + "0"), "2\n11")
  }

  pasta.test("linha que começa com espaço também vai para o histórico") { raiz =>
    assertEquals(digitar(raiz)(" 1 + 1", CIMA + "0"), "2\n11")
  }

  pasta.test("Tab recua a linha") { raiz =>
    conversar(raiz.resolve("historico"))(CONVITE -> "se verdadeiro então\r", "| " -> "\t1\r", "| " -> "fim\r")
    assert(Files.readString(raiz.resolve("historico")).contains("\\n\t1\\nfim"))
  }

  pasta.test("edita no meio da linha") { raiz =>
    assertEquals(digitar(raiz)("12" + ESQUERDA + "9", "escreva \"maçãx" + APAGAR + " é\""), "192\nmaçã é")
  }

  pasta.test("exclamação e aspas escapadas chegam ao programa como foram digitadas") { raiz =>
    assertEquals(digitar(raiz)("escreva \"a!b \\\"c\\\" !!\""), "a!b \"c\" !!")
  }

  pasta.test("seta para cima traz a função inteira, com o recuo") { raiz =>
    val passos = funcao ++ List(CONVITE -> "dobro(4)\r", CONVITE -> (CIMA + CIMA), "fim" -> "\r", CONVITE -> "dobro(5)\r")
    assertEquals(conversar(raiz.resolve("historico"))(passos: _*), "8\n10")
    assert(Files.readString(raiz.resolve("historico")).contains("dobro(n: Inteiro)\\n  n * 2\\nfim"))
  }

  pasta.test("o histórico continua na sessão seguinte") { raiz =>
    assertEquals(digitar(raiz)("20 + 1"), "21")
    assertEquals(digitar(raiz)(CIMA + "0"), "30")
  }

  pasta.test("Ctrl+C desiste do que está sendo digitado e mantém a sessão") { raiz =>
    assertEquals(conversar(raiz.resolve("historico"))(
      CONVITE -> "a = 5\r", CONVITE -> ("a = 6" + CTRL_C),
      CONVITE -> "se verdadeiro então\r", "| " -> CTRL_C,
      CONVITE -> "a\r"), "5")
  }

  pasta.test("duas linhas vazias cancelam e não vão para o histórico") { raiz =>
    assertEquals(conversar(raiz.resolve("historico"))(
      CONVITE -> "1 + 1\r",
      CONVITE -> "se verdadeiro então\r", "| " -> "\r", "| " -> "\r",
      CONVITE -> (CIMA + "\r")), "2\nCancelado.\n2")
  }

  pasta.test("várias linhas coladas são executadas juntas") { raiz =>
    val colado = "\u001b[200~a = 1\nb = 2\na + b\u001b[201~"
    assertEquals(conversar(raiz.resolve("historico"))(CONVITE -> colado, "a + b" -> "\r"), "3")
  }

  pasta.test("a resposta de um 'leia' pode ser editada e não vai para o histórico") { raiz =>
    val instrucao = "imprima \"Desconto em %: \" n = leia_inteiro"
    assertEquals(conversar(raiz.resolve("historico"))(
      CONVITE -> s"$instrucao\r", pergunta("Desconto em %: ") -> s"99$APAGAR${APAGAR}42\r",
      CONVITE -> "n + 1\r"), "Desconto em %: 43")
    // Cada linha do arquivo é 'horário:instrução'
    val guardadas = Files.readAllLines(raiz.resolve("historico")).asScala.map(_.split(":", 2)(1)).toList
    assertEquals(guardadas, List(instrucao, "n + 1"))
  }

  pasta.test("Ctrl+C em um 'leia' cancela só a instrução") { raiz =>
    assertEquals(conversar(raiz.resolve("historico"))(
      CONVITE -> "imprima \"Nome: \" x = leia_texto\r", pergunta("Nome: ") -> ("An" + CTRL_C),
      CONVITE -> "1 + 1\r").stripPrefix("Nome: "), "Cancelado.\n2")
  }

  pasta.test("Ctrl+D em um 'leia' não afeta os próximos") { raiz =>
    val leitura = "imprima \"Nome: \" x = leia_texto\r"
    assertEquals(conversar(raiz.resolve("historico"))(
      CONVITE -> leitura, pergunta("Nome: ") -> CTRL_D,
      CONVITE -> leitura, pergunta("Nome: ") -> "Ana\r",
      CONVITE -> "x\r"), "Nome: Nome: Ana")
  }

  pasta.test("o convite aparece em uma linha nova depois de um 'imprima'") { raiz =>
    assertEquals(digitar(raiz)("imprima \"abc\"", "1"), "abc\n1")
  }

  for ((caso, preparar) <- List[(String, Path => Unit)](
    "sem permissão de escrita" -> (Files.createFile(_, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("r--r--r--")))),
    "com o conteúdo estragado" -> (Files.writeString(_, "isto não é um histórico\n"))))
    pasta.test(s"arquivo de histórico $caso não mostra avisos nem impede o uso") { raiz =>
      val historico = raiz.resolve("historico")
      preparar(historico)
      val avisos = new ByteArrayOutputStream
      val original = System.err
      System.setErr(new java.io.PrintStream(avisos, true))
      try assertEquals(conversar(historico)(CONVITE -> "1 + 1\r", CONVITE -> s"${CIMA}0\r"), "2\n11")
      finally System.setErr(original)
      assertEquals(avisos.toString, "")
    }
}
