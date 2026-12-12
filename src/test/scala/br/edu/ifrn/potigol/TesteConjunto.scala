package br.edu.ifrn.potigol

class TesteConjunto extends ProgramaSuite {

  private val conjuntos = "a = Conjunto(3, 1, 2, 3)\nb = Conjunto(2, 3, 4)\n"

  for (
    (expressao, resultado) <- List(
      "a"                                 -> "{3, 1, 2}",
      "a.tamanho"                         -> "3",
      "a.contém(1)"                       -> "verdadeiro",
      "a.contém(4)"                       -> "falso",
      "a.insira(5)"                       -> "{3, 1, 2, 5}",
      "a.insira(1)"                       -> "{3, 1, 2}",
      "a.remova(1)"                       -> "{3, 2}",
      "a.união(b)"                        -> "{3, 1, 2, 4}",
      "a.interseção(b)"                   -> "{3, 2}",
      "a.diferença(b)"                    -> "{1}",
      "a.selecione(x => x > 1)"           -> "{3, 2}",
      "a.mapeie(x => x mod 2)"            -> "{1, 0}",
      "a.lista.ordene"                    -> "[1, 2, 3]",
      "a.qual_tipo"                       -> "Conjunto",
      "a == Conjunto(1, 2, 3)"            -> "verdadeiro",
      "a == b"                            -> "falso",
      "[1, 2, 1].conjunto"                -> "{1, 2}",
      "\"banana\".lista.conjunto"         -> "{b, a, n}",
      "Conjunto.vazio(0).insira(1)"       -> "{1}",
      "para x em a se x > 1 gere x * 2 fim" -> "[6, 4]")
  ) test(expressao) {
    assertEquals(executar(conjuntos + s"escreva $expressao"), resultado)
  }

  test("conjunto vazio com o tipo declarado") {
    val programa =
      """var vistos: Conjunto[Inteiro] := Conjunto()
        |para n em [1, 2, 1] faça
        |  se vistos.contém(n) então escreva "{n} repetido" fim
        |  vistos := vistos.insira(n)
        |fim
        |escreva vistos""".stripMargin
    assertEquals(executar(programa), "1 repetido\n{1, 2}")
  }
}
