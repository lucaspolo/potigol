package br.edu.ifrn.potigol

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{ Files, Path, Paths }

import scala.jdk.CollectionConverters._
import scala.util.Using

/**
 * Executa cada programa da pasta exemplos com a entrada e a saída esperada que
 * estão em src/test/resources/exemplos, no mesmo caminho.
 */
class TesteExemplos extends ProgramaSuite {

  private val exemplos = Paths.get("exemplos")
  private val esperados = Paths.get("src/test/resources/exemplos")

  private def ler(arquivo: Path): String = new String(Files.readAllBytes(arquivo), UTF_8)

  private def semEspacosFinais(texto: String): String =
    texto.linesIterator.map(_.stripTrailing).mkString("\n").trim

  private val programas = Using.resource(Files.walk(exemplos)) {
    _.iterator.asScala.filter(_.toString.endsWith(".poti")).toList.sorted
  }

  for (programa <- programas) {
    val nome = exemplos.relativize(programa).toString.stripSuffix(".poti")
    test(nome) {
      val entrada = esperados.resolve(s"$nome.in")
      val saida = executar(ler(programa), if (Files.exists(entrada)) ler(entrada) else "")
      assertEquals(semEspacosFinais(saida), semEspacosFinais(ler(esperados.resolve(s"$nome.out"))))
    }
  }
}
