package br.edu.ifrn.potigol

import scala.collection.immutable.VectorMap

import Potigolutil.{ Inteiro, Lista, Lógico }

/**
 * Associa chaves a valores. É imutável, como Lista, e mantém a ordem em que as
 * chaves foram incluídas.
 */
class Mapa[K, V] private (private val pares: VectorMap[K, V]) extends Iterable[(K, V)] {
  def iterator: Iterator[(K, V)] = pares.iterator

  def tamanho: Inteiro = pares.size
  def get(chave: K): V = obtenha(chave, throw ErroExecucao(s"O mapa não tem a chave '$chave'."))
  def obtenha(chave: K, padrao: => V): V = pares.getOrElse(chave, padrao)
  def contem(chave: K): Lógico = pares.contains(chave)
  def contém: K => Lógico = contem

  def atualize(chave: K, valor: V): Mapa[K, V] = new Mapa(pares.updated(chave, valor))
  def remova(chave: K): Mapa[K, V] = new Mapa(pares.removed(chave))
  def +(outro: Mapa[K, V]): Mapa[K, V] = new Mapa(pares ++ outro.pares)

  def chaves: Lista[K] = Lista(pares.keysIterator.toList)
  def valores: Lista[V] = Lista(pares.valuesIterator.toList)
  def lista: Lista[(K, V)] = Lista(pares.toList)

  def selecione(p: (K, V) => Lógico): Mapa[K, V] =
    new Mapa(pares.filter { case (chave, valor) => p(chave, valor) })
  def mapeie[B](f: (K, V) => B): Lista[B] =
    Lista(pares.iterator.map { case (chave, valor) => f(chave, valor) }.toList)

  override def toString: String =
    pares.iterator.map { case (chave, valor) => s"$chave: $valor" }.mkString("{", ", ", "}")
  override def equals(outro: Any): Boolean = outro match {
    case mapa: Mapa[_, _] => pares == mapa.pares
    case _                => false
  }
  override def hashCode: Int = pares.hashCode
}

object Mapa {
  def apply[K, V](pares: (K, V)*): Mapa[K, V] = new Mapa(VectorMap.from(pares))

  /** Os exemplos só informam os tipos, como em Lista.vazia(0). */
  def vazio[K, V](exemploChave: K, exemploValor: V): Mapa[K, V] = Mapa()
}
