package br.edu.ifrn.potigol

class TesteAtribuicaoMultipla extends ProgramaSuite {

  test("valores que contêm vírgula") {
    val programa =
      """f(a, b: Inteiro) = a + b
        |x, y = f(1, 2), 3
        |var l, m := [1, 2], [3, 4]
        |escreva "{x} {y} {l} {m}"
        |l, m := [5, 6], l
        |escreva "{l} {m}"""".stripMargin
    assertEquals(executar(programa), "3 3 [1, 2] [3, 4]\n[5, 6] [1, 2]")
  }

  for (
    (descricao, codigo, nomes, valores, linha) <- List(
      ("var com valores a menos", "var a, b, c := 1, 2", 3, 2, 1),
      ("var com valores a mais", "var a, b, c := 1, 2, 3, 4", 3, 4, 1),
      ("valor com valores a menos", "a, b, c = 1, 2", 3, 2, 1),
      ("valor com valores a mais", "a, b = 1, 2, 3", 2, 3, 1),
      ("atribuição com valores a menos", "var a, b, c := 0\na, b, c := 1, 2", 3, 2, 2),
      ("atribuição com valores a mais", "var a, b := 0\na, b := 1, 2, 3", 2, 3, 2))
  ) test(s"$descricao é um erro") {
    val saida = executar(codigo)
    assert(saida.endsWith(
      s"""São $nomes nomes para $valores valores.
         |Cada nome precisa de exatamente um valor.
         |linha: $linha""".stripMargin), saida)
  }

  test("um único valor continua valendo para todos os nomes") {
    assertEquals(executar("var a, b := 1\na, b := 2\nescreva \"{a} {b}\""), "2 2")
  }
}
