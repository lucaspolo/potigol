package br.edu.ifrn.potigol

import scala.annotation.tailrec
import scala.io.StdIn

/** De onde vêm as entradas do modo interativo. */
trait Digitacao {
  /** A próxima instrução, com todas as linhas dela, ou None se não há mais nada para ler. */
  def proxima(): Option[String]
}

object Digitacao {
  val CONVITE = "potigol> "
  val CONTINUACAO = "       | "

  /** Se a entrada precisa de mais linhas para poder ser executada. */
  def falta(texto: String): Boolean = !cancelada(texto) && Sessao.incompleta(texto)

  /** Duas linhas vazias no fim são o jeito de desistir do que estava sendo digitado. */
  def cancelada(texto: String): Boolean = {
    val linhas = texto.split("\n", -1)
    linhas.size > 2 && linhas.takeRight(2).forall(_.trim.isEmpty) && Sessao.incompleta(texto)
  }
}

/** Lê da entrada padrão, sem edição. É o que se usa quando ela não é um terminal. */
class DigitacaoSimples extends Digitacao {
  import Digitacao._

  def proxima(): Option[String] = leia("")

  @tailrec private def leia(anteriores: String): Option[String] = {
    print(if (anteriores.isEmpty) CONVITE else CONTINUACAO)
    // StdIn é o mesmo que 'leia' usa, para o programa não perder linhas já lidas
    StdIn.readLine() match {
      case null =>
        println()
        Some(anteriores).filter(_.nonEmpty)
      case linha =>
        val texto = anteriores + linha
        if (falta(texto)) leia(texto + "\n") else Some(texto)
    }
  }
}
