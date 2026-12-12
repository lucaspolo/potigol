package br.edu.ifrn.potigol

import scala.collection.mutable
import scala.tools.asm.{ MethodVisitor, Opcodes }
import scala.util.matching.Regex

/**
 * Avisa quando um número não é o que parece: contas que passam do limite do Inteiro
 * e entradas que não são números. O programa continua com o mesmo valor de sempre.
 */
object Numeros {
  private val linhasAvisadas = mutable.Set.empty[Option[Int]]

  /** Volta a avisar sobre todas as linhas. */
  def reinicie(): Unit = linhasAvisadas.synchronized { linhasAvisadas.clear() }

  def some(a: Int, b: Int): Int = confira(a, "+", b, a.toLong + b)
  def subtraia(a: Int, b: Int): Int = confira(a, "-", b, a.toLong - b)
  def multiplique(a: Int, b: Int): Int = confira(a, "*", b, a.toLong * b)

  private def confira(a: Int, operador: String, b: Int, exato: Long): Int = {
    val resultado = exato.toInt
    if (resultado != exato) avise(
      s"$a $operador $b passa do limite do Inteiro, e o resultado ficou $resultado.\n" +
        "Use InteiroGrande para números maiores que 2147483647.")
    resultado
  }

  /** Converte um texto digitado, avisando se ele não for inteiramente um número. */
  def leia[A](texto: String, tipo: String, formato: Regex)(converta: String => A): A = {
    val digitado = texto.trim
    val valor = converta(digitado)
    if (digitado.nonEmpty && !formato.matches(digitado)) avise(
      s"'$digitado' não é um número $tipo, e o valor lido foi $valor." +
        (if (digitado.matches("""-?\d+,\d+""")) "\nUse ponto no lugar da vírgula." else ""))
    valor
  }

  // Uma vez por linha, para um laço não repetir o mesmo aviso milhares de vezes
  private def avise(mensagem: String): Unit = {
    val linha = Linhas.emExecucao(new Throwable().getStackTrace)
    if (linhasAvisadas.synchronized { linhasAvisadas.add(linha) })
      Console.err.println(s"Aviso${linha.fold("")(n => s" na linha $n")}: $mensagem")
  }

  /** Troca as contas com Inteiro do método pelas versões que conferem o limite. */
  class Verificador(destino: MethodVisitor) extends MethodVisitor(Opcodes.ASM9, destino) {
    override def visitInsn(instrucao: Int): Unit = instrucao match {
      case Opcodes.IADD => chame("some")
      case Opcodes.ISUB => chame("subtraia")
      case Opcodes.IMUL => chame("multiplique")
      case _            => super.visitInsn(instrucao)
    }

    private def chame(metodo: String): Unit =
      super.visitMethodInsn(Opcodes.INVOKESTATIC, "br/edu/ifrn/potigol/Numeros", metodo, "(II)I", false)
  }
}
