package br.edu.ifrn.potigol

class TesteExecucao extends ProgramaSuite {

  test("escreva mostra o texto na saída") {
    assertEquals(executar("""escreva "Oi, mundo!""""), "Oi, mundo!")
  }

  test("erro de tipo mostra a mensagem em português e a linha") {
    val saida = executar("a = 1\nescreva x")
    assert(saida.contains("Valor 'x' não declarado."), saida)
    assert(saida.contains("linha: 2"), saida)
  }
}
