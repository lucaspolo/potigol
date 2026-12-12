package br.edu.ifrn.potigol

import java.nio.file.Paths

import scala.annotation.tailrec
import scala.util.{ Failure, Success, Try, Using }

import org.jline.terminal.TerminalBuilder

/** Lê instruções do terminal e mostra o resultado de cada uma. */
object Interativo {
  private val AJUDA =
    """Digite uma instrução ou uma expressão e pressione Enter.
      |Uma instrução que precisa de 'fim' continua na linha seguinte até ficar completa.
      |Para desistir do que está digitando, use Ctrl+C ou duas linhas vazias seguidas.
      |As setas para cima e para baixo trazem as instruções anteriores.
      |
      |  :ajuda  mostra esta ajuda
      |  :sair   termina (Ctrl+D também)""".stripMargin

  /** Usa o terminal até a pessoa sair. */
  def iniciar(versao: String): Unit =
    Try(TerminalBuilder.builder.system(true).systemOutput(TerminalBuilder.SystemOutput.SysOut).dumb(false).build) match {
      case Success(terminal) =>
        Using.resource(terminal) { terminal =>
          val digitacao = new DigitacaoNoTerminal(terminal, Paths.get(System.getProperty("user.home"), ".potigol_historico"))
          digitacao.usando { executar(versao, digitacao) }
        }
      // A entrada ou a saída está ligada a um arquivo ou a outro programa
      case Failure(_) => executar(versao, new DigitacaoSimples)
    }

  def executar(versao: String, digitacao: Digitacao): Unit = {
    println(s"Potigol $versao\nDigite :ajuda para ver a ajuda ou :sair para terminar.")
    val sessao = new Sessao

    @tailrec def continue(): Unit = digitacao.proxima().map(texto => (texto.trim, texto)) match {
      case None | Some((":sair", _)) =>
      case Some((":ajuda", _)) =>
        println(AJUDA)
        continue()
      case Some((comando, _)) if comando.startsWith(":") =>
        println(s"Não conheço o comando '$comando'. Digite :ajuda para ver os comandos.")
        continue()
      case Some((_, texto)) =>
        execute(sessao, texto)
        continue()
    }
    continue()
  }

  private def execute(sessao: Sessao, texto: String): Unit = {
    // Ctrl+D em um 'leia' vale só para ele
    Potigolutil.eof = false
    sessao.execute(texto + "\n") match {
      case Sessao.Incompleto(_) if Digitacao.cancelada(texto) => println("Cancelado.")
      case Sessao.Incompleto(mensagem)                        => println(mensagem)
      case Sessao.Valor(valor) =>
        if (valor != (())) Potigolutil.escreva(if (valor == null) "nulo" else valor)
      case Sessao.Erro(numero, mensagem) =>
        println(numero.filter(_ => texto.contains('\n')).fold("")(n => s"linha $n: ") + mensagem)
    }
  }
}
