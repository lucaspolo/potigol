package br.edu.ifrn.potigol

class TesteLista extends ProgramaSuite {

  for (
    (expressao, resultado) <- List(
      "a.soma"                         -> "9",
      "[1.5, 2.0].soma"                -> "3.5",
      "[1].cauda.soma"                 -> "0",
      "a.mutável.soma"                 -> "9",
      "a.máximo"                       -> "3",
      "a.mínimo"                       -> "1",
      "[1.5, 2.5].máximo"              -> "2.5",
      "[\"b\", \"a\"].mínimo"          -> "a",
      "a.únicos"                       -> "[3, 1, 2]",
      "a.mutável.únicos"               -> "[3, 1, 2]",
      "a.conte(x => x > 1)"            -> "3",
      "a.conte(x => x > 9)"            -> "0",
      "a.agrupe(x => x mod 2)"         -> "{1: [3, 1, 3], 0: [2]}",
      "a.agrupe(x => x mod 2)[1].soma" -> "7",
      "a.maximo + a.minimo"            -> "4",
      "a.unicos.tamanho"               -> "3")
  ) test(expressao) {
    assertEquals(executar(s"a = [3, 1, 2, 3]\nescreva $expressao"), resultado)
  }

  for ((metodo, nome) <- List("máximo" -> "máximo", "minimo" -> "mínimo"))
    test(s"$metodo de uma lista vazia") {
      val saida = executar(s"a = [1].cauda\nescreva a.$metodo")
      assert(saida.endsWith(s"Uma lista vazia não tem '$nome'.\nlinha: 2"), saida)
    }

  test("agrupe chama a função uma vez para cada item") {
    val programa =
      """var chamadas := 0
        |chave(x: Inteiro)
        |  chamadas := chamadas + 1
        |  x mod 2
        |fim
        |a = [1, 2, 3].agrupe(chave)
        |escreva chamadas""".stripMargin
    assertEquals(executar(programa), "3")
  }
}
