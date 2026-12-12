package br.edu.ifrn.potigol

import java.nio.file.Files

class TesteArquivo extends ProgramaSuite {

  private val arquivo = FunFixture[String](
    setup = _ => Files.createTempFile("saida", ".txt").toString.replace('\\', '/'),
    teardown = caminho => Files.delete(java.nio.file.Paths.get(caminho)))

  arquivo.test("salve com anexar preserva o conteúdo anterior") { caminho =>
    val programa =
      s"""Arquivo.salve("$caminho", "linha1\\n")
         |Arquivo.salve("$caminho", "linha2\\n", verdadeiro)
         |escreva Arquivo.leia("$caminho")""".stripMargin
    assertEquals(executar(programa), "[linha1, linha2]")
  }

  arquivo.test("salve sem anexar substitui o conteúdo anterior") { caminho =>
    val programa =
      s"""Arquivo.salve("$caminho", "linha1\\n")
         |Arquivo.salve("$caminho", "linha2\\n")
         |escreva Arquivo.leia("$caminho")""".stripMargin
    assertEquals(executar(programa), "[linha2]")
  }
}
