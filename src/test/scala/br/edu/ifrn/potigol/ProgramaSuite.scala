package br.edu.ifrn.potigol

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Files

/** Base dos testes que executam programas Potigol do início ao fim. */
abstract class ProgramaSuite extends munit.FunSuite {

  /** Executa o programa como na linha de comando e devolve tudo que ele imprimiu. */
  def executar(codigo: String): String = {
    val arquivo = Files.createTempFile("teste", ".poti")
    try {
      Files.write(arquivo, codigo.getBytes(UTF_8))
      val saida = new ByteArrayOutputStream
      Console.withOut(saida) { Principal.main(arquivo.toString) }
      saida.toString("UTF-8").trim
    } finally Files.delete(arquivo)
  }
}
