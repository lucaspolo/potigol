package br.edu.ifrn.potigol

import java.io.{ ByteArrayOutputStream, FilterOutputStream, OutputStream, PrintStream, Reader }
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Path
import java.time.Instant
import java.util.logging.{ Level, Logger }

import scala.annotation.tailrec

import org.jline.reader._
import org.jline.reader.LineReader.Option.{ DISABLE_EVENT_EXPANSION, HISTORY_IGNORE_SPACE, INSERT_TAB }
import org.jline.reader.impl.DefaultParser
import org.jline.reader.impl.history.DefaultHistory
import org.jline.terminal.Terminal
import org.jline.utils.WriterOutputStream

/** Lê de um terminal, com edição e com o histórico guardado em um arquivo. */
class DigitacaoNoTerminal(terminal: Terminal, historico: Path, saida: OutputStream) extends Digitacao {
  import Digitacao._

  // A saída padrão do Java no Windows usa a página de código do terminal, que pode não ter
  // letras como 'ã'. A JLine escreve em Unicode
  def this(terminal: Terminal, historico: Path) =
    this(terminal, historico, new WriterOutputStream(terminal.writer, UTF_8))

  // Se não dá para ler ou gravar o histórico, a JLine mostraria a pilha do erro a cada
  // instrução. Sem os avisos, ele só deixa de valer para a próxima sessão
  private val avisosDaJLine = Logger.getLogger("org.jline")
  avisosDaJLine.setLevel(Level.OFF)

  // Uma instrução de várias linhas é editada e guardada no histórico inteira
  private val analisador = new DefaultParser {
    override def parse(texto: String, cursor: Int, contexto: Parser.ParseContext): ParsedLine =
      if (contexto == Parser.ParseContext.ACCEPT_LINE && falta(texto)) throw new EOFError(-1, -1, "incompleta")
      else super.parse(texto, cursor, contexto)
  }

  private val instrucoes = leitor
    .parser(analisador)
    .history(new DefaultHistory {
      override def add(momento: Instant, texto: String): Unit = if (!cancelada(texto)) super.add(momento, texto)
    })
    .variable(LineReader.HISTORY_FILE, historico)
    .variable(LineReader.SECONDARY_PROMPT_PATTERN, CONTINUACAO)
    // Código pode começar com espaços, e Tab serve para recuar
    .option(HISTORY_IGNORE_SPACE, false)
    .option(INSERT_TAB, true)
    .build

  // O que o programa pede com 'leia' tem edição, mas não se mistura ao histórico
  private val respostas = leitor.build

  // Sem essa opção a JLine trata '!' como comando e apaga as barras de "\""
  private def leitor: LineReaderBuilder =
    LineReaderBuilder.builder.terminal(terminal).option(DISABLE_EVENT_EXPANSION, true)

  private val tela = new LinhaAtual

  @tailrec final def proxima(): Option[String] = {
    if (tela.linha.nonEmpty) println()
    val texto =
      try Some(instrucoes.readLine(CONVITE))
      catch {
        case _: UserInterruptException => Some("")
        case _: EndOfFileException     => None
      }
    if (texto.contains("")) proxima() else texto
  }

  /** Executa a ação com 'leia' e 'escreva' usando este terminal. */
  def usando(acao: => Unit): Unit =
    Console.withOut(new PrintStream(tela, true, UTF_8)) { Console.withIn(Respostas) { acao } }

  private object Respostas extends Reader {
    private var restante = ""

    override def read(destino: Array[Char], inicio: Int, tamanho: Int): Int = {
      if (restante.isEmpty) restante = resposta().fold("")(_ + "\n")
      val lidos = restante.length.min(tamanho)
      restante.getChars(0, lidos, destino, inicio)
      restante = restante.drop(lidos)
      if (lidos == 0) -1 else lidos
    }

    override def close(): Unit = ()

    private def resposta(): Option[String] = {
      // A JLine reescreve a linha ao editar. Sem conhecer a pergunta que o programa
      // escreveu antes com 'imprima', ela a apagaria
      val pergunta = tela.linha
      terminal.writer.print("\r")
      try Some(respostas.readLine(pergunta.replace("%", "%%")))
      catch {
        case _: UserInterruptException => throw ErroExecucao("Cancelado.")
        case _: EndOfFileException     => None
      } finally tela.esqueca()
    }
  }

  /** Repassa o que é escrito e lembra o que já há na linha em que o cursor está. */
  private class LinhaAtual extends FilterOutputStream(saida) {
    private val bytes = new ByteArrayOutputStream

    def linha: String = bytes.toString(UTF_8)
    def esqueca(): Unit = bytes.reset()

    override def write(byte: Int): Unit = write(Array(byte.toByte), 0, 1)
    override def write(novos: Array[Byte], inicio: Int, tamanho: Int): Unit = {
      saida.write(novos, inicio, tamanho)
      val quebra = novos.lastIndexOf('\n'.toByte, inicio + tamanho - 1)
      if (quebra >= inicio) bytes.reset()
      val comeco = (quebra + 1).max(inicio)
      bytes.write(novos, comeco, inicio + tamanho - comeco)
    }
  }
}
