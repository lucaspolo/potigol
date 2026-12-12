package br.edu.ifrn.potigol

import java.io.{ BufferedReader, InputStreamReader }

import scala.annotation.tailrec
import scala.io.StdIn
import scala.util.Properties

/** Lê instruções do terminal e mostra o resultado de cada uma. */
object Interativo {
  private val AJUDA =
    """Digite uma instrução ou uma expressão e pressione Enter.
      |Uma instrução que precisa de 'fim' continua na linha seguinte até ficar completa.
      |Duas linhas vazias seguidas cancelam o que estava sendo digitado.
      |
      |  :ajuda  mostra esta ajuda
      |  :sair   termina (Ctrl+D também, ou Ctrl+Z e Enter no Windows)""".stripMargin

  /** Usa o terminal até a pessoa sair. */
  def iniciar(versao: String): Unit =
    // O terminal do Windows costuma não ser UTF-8, e 'então' chegaria com outra letra
    Option(System.console).filter(_ => Properties.isWin) match {
      case Some(terminal) =>
        Console.withIn(new BufferedReader(new InputStreamReader(System.in, terminal.charset))) { executar(versao) }
      case None => executar(versao)
    }

  def executar(versao: String): Unit = {
    println(s"Potigol $versao\nDigite :ajuda para ver a ajuda ou :sair para terminar.")
    val sessao = new Sessao

    @tailrec def continue(anteriores: List[String], pendencia: String): Unit = {
      print(if (anteriores.isEmpty) "potigol> " else "       | ")
      // StdIn é o mesmo que 'leia' usa, para o programa não perder linhas já lidas
      StdIn.readLine() match {
        case null =>
          println(if (anteriores.isEmpty) "" else s"\n$pendencia")
        case comando if anteriores.isEmpty && comando.trim.startsWith(":") =>
          comando.trim match {
            case ":sair"  =>
            case ":ajuda" =>
              println(AJUDA)
              continue(Nil, "")
            case outro =>
              println(s"Não conheço o comando '$outro'. Digite :ajuda para ver os comandos.")
              continue(Nil, "")
          }
        case linha if linha.trim.isEmpty && anteriores.lastOption.exists(_.trim.isEmpty) =>
          println("Cancelado.")
          continue(Nil, "")
        case linha =>
          val entrada = anteriores :+ linha
          sessao.execute(entrada.mkString("", "\n", "\n")) match {
            case Sessao.Incompleto(mensagem) => continue(entrada, mensagem)
            case Sessao.Valor(valor) =>
              if (valor != (())) Potigolutil.escreva(if (valor == null) "nulo" else valor)
              continue(Nil, "")
            case Sessao.Erro(numero, mensagem) =>
              println(numero.filter(_ => entrada.size > 1).fold("")(n => s"linha $n: ") + mensagem)
              continue(Nil, "")
          }
      }
    }
    continue(Nil, "")
  }
}
