package br.edu.ifrn.potigol

import java.io.IOException
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{ Files, Paths }

import scala.jdk.CollectionConverters._

import com.twitter.util.Eval

/** Um erro do programa. A linha começa em 1. */
case class Problema(linha: Int, mensagem: String)

/** Procura erros em um programa sem executá-lo. */
object Verificador {
  private val SEM_PROBLEMAS = 0
  private val COM_PROBLEMAS = 1
  private val NAO_VERIFICADO = 2

  /** Atende 'potigol --verificar' e devolve o código de saída. */
  def executar(argumentos: Array[String]): Int =
    argumentos.filterNot(_.startsWith("--")).lastOption match {
      case None =>
        Console.err.println("Uso: potigol --verificar arquivo.poti\nUse - no lugar do arquivo para ler da entrada padrão.")
        NAO_VERIFICADO
      case Some(arquivo) =>
        try {
          val problemas = verifique(linhasDe(arquivo))
          println(texto(problemas))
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
      val mensagem =
        if (partes.lift(indice).exists(_.count(_ == '\n') > 1)) s"O arquivo usado aqui tem um erro.\n${problema.mensagem}"
        else problema.mensagem
      problema.copy(linha = indice + 1, mensagem = mensagem)
    }.distinct
  }

  private def problemas(codigo: String): List[Problema] =
    try errosDeTipo(Principal.getListnerFromString(codigo).getSaida)
    catch { case erro: ErroSintaxe => List(Problema(erro.getLinha, erro.getMessage)) }

  private val erroNaLinha = """(?s)error: line (\d+): .*""".r

  private def errosDeTipo(codigoScala: String): List[Problema] = {
    val linhas = new Linhas(codigoScala)
    val eval = new Eval(None)
    try {
      eval.check(codigoScala)
      Nil
    } catch {
      case excecao: eval.CompilerException =>
        excecao.messages.map(_.mkString("\n")).collect {
          case erro @ erroNaLinha(linha) => Problema(linhas.linhaPotigol(linha.toInt), Erros.traduzir(erro))
        }.sortBy(_.linha)
    }
  }

  private def texto(problemas: List[Problema]): String =
    if (problemas.isEmpty) "Nenhum erro encontrado."
    else problemas.map(p => s"linha ${p.linha}: ${p.mensagem}").mkString("\n")
}
