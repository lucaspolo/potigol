package br.edu.ifrn.potigol

import scala.tools.asm.{ ClassReader, ClassVisitor, ClassWriter, Label, MethodVisitor, Opcodes }

/** Relaciona as linhas do código Scala gerado com as do programa Potigol. */
class Linhas(codigoScala: String) {
  private val marca = """\s*/\*Codigo: (\d+) \*/.*""".r

  private val potigol: IndexedSeq[Int] =
    codigoScala.split("\n").toIndexedSeq.scanLeft(1) {
      case (_, marca(linha)) => linha.toInt
      case (atual, _)        => atual
    }

  def linhaPotigol(linhaScala: Int): Int =
    potigol(linhaScala.max(0).min(potigol.size - 1))
}

object Linhas {
  /** Prefixo das classes geradas pelo Eval. */
  private val PROGRAMA = "Evaluator__"

  /** Linha do programa que estava em execução, para pilhas de classes já traduzidas. */
  def emExecucao(pilha: Array[StackTraceElement]): Option[Int] =
    pilha.find(_.getClassName.startsWith(PROGRAMA)).map(_.getLineNumber)

  /**
   * Prepara uma classe gerada: as linhas que aparecem na pilha de execução passam a ser
   * as do programa Potigol e as contas com Inteiro avisam quando passam do limite.
   */
  def traduza(classe: Array[Byte], linha: Int => Int): Array[Byte] = {
    val leitor = new ClassReader(classe)
    val escritor = new ClassWriter(leitor, 0)
    leitor.accept(new ClassVisitor(Opcodes.ASM9, escritor) {
      override def visitMethod(acesso: Int, nome: String, descritor: String,
                               assinatura: String, excecoes: Array[String]): MethodVisitor =
        new Numeros.Verificador(super.visitMethod(acesso, nome, descritor, assinatura, excecoes)) {
          override def visitLineNumber(numero: Int, inicio: Label): Unit =
            super.visitLineNumber(linha(numero), inicio)
        }
    }, 0)
    escritor.toByteArray
  }
}
