package br.edu.ifrn.potigol

class TesteTipoVazio extends ProgramaSuite {

  test("tipo sem membros") {
    assertEquals(executar("tipo Vazio\nfim\nq = Vazio()\nescreva q"), "Vazio()")
  }

  test("tipo abstrato sem membros") {
    val programa =
      """tipo abstrato Forma
        |fim
        |tipo Quadrado: Forma
        |  lado: Inteiro
        |fim
        |f: Forma = Quadrado(2)
        |escreva f""".stripMargin
    assertEquals(executar(programa), "Quadrado(2)")
  }
}
