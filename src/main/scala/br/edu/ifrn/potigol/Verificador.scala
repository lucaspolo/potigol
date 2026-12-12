package br.edu.ifrn.potigol

import java.io.IOException
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{ Files, Paths }

import scala.jdk.CollectionConverters._

import com.twitter.util.Eval

/** Um erro do programa. A linha e a coluna começam em 1; a coluna só é conhecida nos erros de sintaxe. */
case class Problema(linha: Int, coluna: Option[Int], mensagem: String)

/** Procura erros em um programa sem executá-lo. */
object Verificador {
  private val SEM_PROBLEMAS = 0
  private val COM_PROBLEMAS = 1
  private val NAO_VERIFICADO = 2

  /** Atende 'potigol --verificar' e devolve o código de saída. */
  def executar(argumentos: Array[String]): Int =
    argumentos.filterNot(_.startsWith("--")).lastOption match {
      case None =>
        Console.err.println("Uso: potigol --verificar [--json] arquivo.poti\nUse - no lugar do arquivo para ler da entrada padrão.")
        NAO_VERIFICADO
      case Some(arquivo) =>
        try {
          val problemas = verifique(linhasDe(arquivo))
          println(if (argumentos.contains("--json")) json(problemas) else texto(problemas))
          if (problemas.isEmpty) SEM_PROBLEMAS else COM_PROBLEMAS
        } catch {
          case _: IOException =>
            Console.err.println(s"Erro: Não consegui ler o arquivo $arquivo.")
            NAO_VERIFICADO
        }
    }

  private def linhasDe(arquivo: String): List[String] =
    if (arquivo == "-") Console.in.lines.iterator.asScala.toList
    else Files.readAllLines(Paths.get(arquivo), UTF_8).asScala.toList

  def verifique(linhas: List[String]): List[Problema] = {
    val partes = linhas.map(Principal.expandir(_))
    // Cada 'use' de arquivo vira várias linhas do código analisado
    val inicios = partes.scanLeft(1)((inicio, parte) => inicio + parte.count(_ == '\n'))
    problemas(partes.mkString).map { problema =>
      val indice = inicios.lastIndexWhere(_ <= problema.linha).min(linhas.size - 1).max(0)
      if (partes.lift(indice).exists(_.count(_ == '\n') > 1))
        Problema(indice + 1, None, s"O arquivo usado aqui tem um erro.\n${problema.mensagem}")
      else problema.copy(linha = indice + 1)
    }.distinct
  }

  private def problemas(codigo: String): List[Problema] =
    try errosDeTipo(Principal.getListnerFromString(codigo).getSaida)
    catch { case erro: ErroSintaxe => List(Problema(erro.getLinha, Some(erro.getColuna), erro.getMessage)) }

  private val erroNaLinha = """(?s)error: line (\d+): .*""".r

  private def errosDeTipo(codigoScala: String): List[Problema] = {
    val linhas = new Linhas(codigoScala)
    val eval = new Eval(None)
    try {
      eval.check(codigoScala)
      Nil
    } catch {
      case excecao: eval.CompilerException => problemas(excecao.messages, linhas)
    }
  }

  /** Traduz as mensagens do compilador de Scala, na ordem das linhas. */
  def problemas(mensagens: List[List[String]], linhas: Linhas): List[Problema] =
    mensagens.map(_.mkString("\n")).collect {
      case erro @ erroNaLinha(linha) => Problema(linhas.linhaPotigol(linha.toInt), None, Erros.traduzir(erro))
    }.sortBy(_.linha)

  private def texto(problemas: List[Problema]): String =
    if (problemas.isEmpty) "Nenhum erro encontrado."
    else problemas.map(p => s"linha ${p.linha}: ${p.mensagem}").mkString("\n")

  private def json(problemas: List[Problema]): String =
    problemas.map { p =>
      val campos = List("linha" -> p.linha.toString) ++ p.coluna.map("coluna" -> _.toString) ++
        List("mensagem" -> textoJson(p.mensagem))
      campos.map { case (nome, valor) => s"${textoJson(nome)}: $valor" }.mkString("{", ", ", "}")
    }.mkString("{\"problemas\": [", ", ", "]}")

  // Só com ASCII o resultado não depende da codificação do terminal, que no Windows pode não ser UTF-8
  private def textoJson(texto: String): String = texto.flatMap {
    case '"'                      => "\\\""
    case '\\'                     => "\\\\"
    case '\n'                     => "\\n"
    case c if c < ' ' || c > '~'  => f"\\u${c.toInt}%04x"
    case c                        => c.toString
  }.mkString("\"", "", "\"")
}
