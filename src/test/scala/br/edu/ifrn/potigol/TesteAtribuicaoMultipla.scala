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
}
