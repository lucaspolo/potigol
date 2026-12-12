package br.edu.ifrn.potigol

/** Erro do programa durante a execução, com a mensagem pronta para quem programa. */
case class ErroExecucao(mensagem: String) extends RuntimeException(mensagem)

object ErroExecucao {

  /**
   * Converte a posição Potigol em índice e faz o acesso. As posições começam em 1
   * e as negativas contam a partir do fim.
   *
   * O tamanho só é conferido depois da falha porque calculá-lo percorre a lista toda.
   */
  def naPosicao[A](colecao: String, posicao: Int, tamanho: => Int)(acesso: Int => A): A =
    try acesso(if (posicao > 0) posicao - 1 else tamanho + posicao)
    catch { case _: IndexOutOfBoundsException => throw posicaoInvalida(colecao, posicao, tamanho) }

  private def posicaoInvalida(colecao: String, posicao: Int, tamanho: Int): ErroExecucao = {
    val (artigo, item) = if (colecao == "texto") ("O", "caractere") else ("A", "elemento")
    if (posicao == 0)
      ErroExecucao(s"Não existe a posição 0.\nA primeira posição d${artigo.toLowerCase} $colecao é 1 e a última é -1.")
    else {
      val quantos = if (tamanho == 1) s"1 $item" else s"$tamanho ${item}s"
      ErroExecucao(s"$artigo $colecao tem $quantos e você pediu a posição $posicao.")
    }
  }
}
