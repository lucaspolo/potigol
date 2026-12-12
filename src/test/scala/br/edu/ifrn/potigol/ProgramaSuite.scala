package br.edu.ifrn.potigol

import java.io.{ ByteArrayOutputStream, StringReader }
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Files

/** Base dos testes que executam programas Potigol do início ao fim. */
abstract class ProgramaSuite extends munit.FunSuite {

  /** Executa o programa como na linha de comando e devolve tudo que ele imprimiu. */
  def executar(codigo: String, entrada: String = ""): String = executarComAvisos(codigo, entrada)._1

  /** Como executar, mas devolve também o que saiu na saída de erros. */
  def executarComAvisos(codigo: String, entrada: String = ""): (String, String) = {
    val arquivo = Files.createTempFile("teste", ".poti")
    try {
      Files.write(arquivo, codigo.getBytes(UTF_8))
      val saida, avisos = new ByteArrayOutputStream
      // 'eof' é global e continuaria verdadeiro para o próximo teste
      Potigolutil.eof = false
      Console.withOut(saida) {
        Console.withErr(avisos) {
          Console.withIn(new StringReader(entrada)) { Principal.main(arquivo.toString) }
        }
      }
      (saida.toString("UTF-8").trim, avisos.toString("UTF-8").trim)
    } finally Files.delete(arquivo)
  }
}
