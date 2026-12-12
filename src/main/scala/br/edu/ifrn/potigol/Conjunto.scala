package br.edu.ifrn.potigol

import scala.collection.immutable.VectorMap

import Potigolutil.{ Inteiro, Lista, Lógico }

/**
 * Coleção sem valores repetidos. É imutável, como Lista, e mantém a ordem em que
 * os valores foram incluídos.
 */
class Conjunto[T] private (private val itens: VectorMap[T, Unit]) extends Iterable[T] {
  def iterator: Iterator[T] = itens.keysIterator

  def tamanho: Inteiro = itens.size
  def contem(valor: T): Lógico = itens.contains(valor)
  def contém: T => Lógico = contem

  def insira(valor: T): Conjunto[T] = new Conjunto(itens.updated(valor, ()))
  def remova(valor: T): Conjunto[T] = new Conjunto(itens.removed(valor))

  def uniao(outro: Conjunto[T]): Conjunto[T] = new Conjunto(itens ++ outro.itens)
  def união: Conjunto[T] => Conjunto[T] = uniao
  def intersecao(outro: Conjunto[T]): Conjunto[T] = selecione(outro.contem)
  def interseção: Conjunto[T] => Conjunto[T] = intersecao
  def diferenca(outro: Conjunto[T]): Conjunto[T] = selecione(!outro.contem(_))
  def diferença: Conjunto[T] => Conjunto[T] = diferenca

  def selecione(p: T => Lógico): Conjunto[T] = Conjunto(iterator.filter(p).toSeq: _*)
  def mapeie[B](f: T => B): Conjunto[B] = Conjunto(iterator.map(f).toSeq: _*)
  def lista: Lista[T] = Lista(iterator.toList)

  override def toString: String = iterator.mkString("{", ", ", "}")
  override def equals(outro: Any): Boolean = outro match {
    case conjunto: Conjunto[_] => itens == conjunto.itens
    case _                     => false
  }
  override def hashCode: Int = itens.hashCode
}

object Conjunto {
  def apply[T](valores: T*): Conjunto[T] = new Conjunto(VectorMap.from(valores.map(valor => (valor, ()))))

  /** O exemplo só informa o tipo, como em Lista.vazia(0). */
  def vazio[T](exemplo: T): Conjunto[T] = Conjunto()
}
