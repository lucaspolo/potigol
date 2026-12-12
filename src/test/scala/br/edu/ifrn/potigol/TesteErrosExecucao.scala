package br.edu.ifrn.potigol

class TesteErrosExecucao extends ProgramaSuite {

  private def verificarErro(codigo: String, mensagem: String, linha: Int)(
      implicit loc: munit.Location): Unit = {
    val saida = executar(codigo)
    assert(saida.contains("*** Erro de execução ***"), saida)
    assert(saida.contains(mensagem) && saida.endsWith(s"\nlinha: $linha"), saida)
  }

  test("mostra a linha do programa em que o erro aconteceu") {
    verificarErro("escreva \"ok\"\n\na = 0\nescreva 10 div a", "", 4)
  }

  test("mostra a linha dentro da função, e não a da chamada") {
    verificarErro(
      """f(a: Inteiro)
        |  b = a + 1
        |  10 div a
        |fim
        |escreva f(0)""".stripMargin, "", 3)
  }

  test("mostra a linha dentro de uma função anônima") {
    verificarErro(
      """a = [1, 0]
        |escreva a.mapeie(x =>
        |  10 div x)""".stripMargin, "", 3)
  }

  test("o que o programa imprimiu antes do erro é mantido") {
    assert(executar("escreva \"antes\"\nescreva 1 div 0").startsWith("antes\n"))
  }
}
