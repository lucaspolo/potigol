package br.edu.ifrn.potigol

class TesteErrosSintaxe extends ProgramaSuite {

  private def verificarErro(codigo: String, mensagem: String, linha: Int)(
      implicit loc: munit.Location): Unit = {
    val saida = executar(codigo)
    assert(saida.endsWith(s"$mensagem\nlinha: $linha"), saida)
    assert(!saida.linesIterator.contains("executou"), saida)
  }

  test("bloco sem fim não é executado") {
    verificarErro(
      """escreva "executou"
        |se 2 > 1 então
        |  escreva "maior"
        |# comentário final""".stripMargin,
      "O programa terminou antes do esperado.\nSerá que falta um 'fim'?", 3)
  }

  test("parêntese não fechado") {
    verificarErro("escreva \"executou\"\nx = (3 + 4\nescreva x",
      "Eu não esperava encontrar 'escreva' aqui.", 3)
  }

  test("fim sobrando") {
    verificarErro("escreva \"executou\"\nfim\nescreva 2",
      "Eu não esperava encontrar 'fim' aqui.", 2)
  }

  test("símbolo desconhecido") {
    verificarErro("escreva \"executou\"\na = 1 ? 2",
      "Eu não reconheço o símbolo '?'.", 2)
  }

  test("programa incompleto") {
    verificarErro("escreva \"executou\"\na =",
      "O programa terminou antes do esperado.", 2)
  }
}
