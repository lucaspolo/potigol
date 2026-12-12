package br.edu.ifrn.potigol

class TesteTipos extends ProgramaSuite {

  test("tipo genérico com mais de um parâmetro") {
    val programa =
      """f(a: Either[Inteiro, Lista[Texto]]): Texto = "{a}"
        |escreva f(Left(1))
        |escreva f(Right(["x"]))""".stripMargin
    assertEquals(executar(programa), "Left(1)\nRight([x])")
  }
}
