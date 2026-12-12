package br.edu.ifrn.potigol

import java.nio.file.Path

class TesteCorpus extends ScriptSuite {

  // Responde com a própria entrada, então um caso está certo quando .in e .out são iguais
  private val eco = """case "$3" in *lento.poti) sleep 5 ;; *) cat ;; esac"""

  private def caso(raiz: Path, nome: String, entrada: String, saida: String): Unit = {
    escrever(raiz.resolve(s"src/100/$nome.poti"), "")
    escrever(raiz.resolve(s"src/100/exemplos/$nome-1.in"), entrada)
    escrever(raiz.resolve(s"src/100/exemplos/$nome-1.out"), saida)
  }

  private def corpus(raiz: Path): (Int, String) = {
    javaFalso(raiz, eco)
    val jar = escrever(raiz.resolve("potigol.jar"), "")
    rodar(raiz, "testes/corpus.sh", raiz.resolve("src").toString, jar.toString)("LIMITE" -> "1")
  }

  pasta.test("todas as saídas corretas, ignorando espaços no fim das linhas") { raiz =>
    caso(raiz, "1001", "a\nb\n", "a  \r\nb")
    caso(raiz, "1002", "c\n", "c\n")
    assertEquals(corpus(raiz), (0, "2 de 2 corretos"))
  }

  pasta.test("mostra os casos com problema e termina com erro") { raiz =>
    caso(raiz, "1001", "a\n", "a\n")
    caso(raiz, "1002", "c\n", "d\n")
    caso(raiz, "lento", "c\n", "c\n")
    escrever(raiz.resolve("src/100/exemplos/1003-1.in"), "")
    val (codigo, saida) = corpus(raiz)
    assertEquals(codigo, 1)
    val linhas = saida.linesIterator.map(_.replaceAll(" +/.*/", " ")).toList
    assertEquals(linhas, List("DEMOROU lento-1.in", "DIFERENTE 1002-1.in",
      "SEM PROGRAMA 1003-1.in", "1 de 4 corretos"))
  }
}
