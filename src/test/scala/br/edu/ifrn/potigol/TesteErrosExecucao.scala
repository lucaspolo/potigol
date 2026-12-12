package br.edu.ifrn.potigol

class TesteErrosExecucao extends ProgramaSuite {

  private def verificarErro(codigo: String, mensagem: String, linha: Int)(
      implicit loc: munit.Location): Unit = {
    val saida = executar(codigo)
    assert(saida.contains("*** Erro de execução ***"), saida)
    assert(saida.contains(s"\n$mensagem") && saida.endsWith(s"\nlinha: $linha"), saida)
  }

  test("mostra a linha do programa em que o erro aconteceu") {
    verificarErro("escreva \"ok\"\n\na = 0\nescreva 10 div a", "Divisão por zero.", 4)
  }

  test("mostra a linha dentro da função, e não a da chamada") {
    verificarErro(
      """f(a: Inteiro)
        |  b = a + 1
        |  10 div a
        |fim
        |escreva f(0)""".stripMargin, "Divisão por zero.", 3)
  }

  test("mostra a linha dentro de uma função anônima") {
    verificarErro(
      """a = [1, 0]
        |escreva a.mapeie(x =>
        |  10 div x)""".stripMargin, "Divisão por zero.", 3)
  }

  test("o que o programa imprimiu antes do erro é mantido") {
    assert(executar("escreva \"antes\"\nescreva 1 div 0").startsWith("antes\n"))
  }

  for (
    (codigo, mensagem) <- List(
      "escreva [1, 2, 3][10]"          -> "A lista tem 3 elementos e você pediu a posição 10.",
      "escreva [1][-2]"                -> "A lista tem 1 elemento e você pediu a posição -2.",
      "escreva [1, 2, 3][0]"           -> "Não existe a posição 0.\nA primeira posição da lista é 1 e a última é -1.",
      "escreva [1, 2].mutável[3]"      -> "A lista tem 2 elementos e você pediu a posição 3.",
      "escreva [1, 2].atualize(3, 0)"  -> "A lista tem 2 elementos e você pediu a posição 3.",
      "[1, 2].mutável.atualize(3, 0)"  -> "A lista tem 2 elementos e você pediu a posição 3.",
      "a = \"abc\"\nescreva a[4]"      -> "O texto tem 3 caracteres e você pediu a posição 4.",
      "escreva [1].cauda.cabeça"       -> "Uma lista vazia não tem 'cabeça'.",
      "escreva [1].cauda.último"       -> "Uma lista vazia não tem 'último'.",
      "escreva [1].cauda.cauda"        -> "Uma lista vazia não tem 'cauda'.",
      "escreva [1].cauda.mutável.cauda" -> "Uma lista vazia não tem 'cauda'.",
      "escreva [1].cauda.injete((a, b: Inteiro) => a + b)" -> "'injete' em uma lista vazia precisa de um valor inicial.",
      "escreva \"a\".cauda.cabeça"     -> "Um texto vazio não tem 'cabeça'.",
      "escreva \"a\".cauda.cauda"      -> "Um texto vazio não tem 'cauda'.")
  ) test(codigo.replace("\n", "; ")) {
    verificarErro(codigo, mensagem, codigo.count(_ == '\n') + 1)
  }

  test("nenhum caso do escolha combina") {
    verificarErro(
      """a = [1, 2]
        |escolha a
        |  caso [] => escreva "vazia"
        |fim""".stripMargin,
      "Nenhum 'caso' do 'escolha' serve para o valor [1, 2].", 2)
  }

  test("recursão sem caso de parada") {
    verificarErro("f(n: Inteiro): Inteiro = 1 + f(n + 1)\nescreva f(1)",
      "Uma função chamou a si mesma vezes demais.\nSerá que falta o caso em que ela para?", 1)
  }

  test("arquivo que não existe") {
    verificarErro("escreva Arquivo.leia(\"nao_existe.txt\")",
      "Não consegui abrir o arquivo 'nao_existe.txt'.", 1)
  }

  test("valor nulo") {
    verificarErro("a: Texto = nulo\nescreva a.length", "Um valor 'nulo' foi usado como se existisse.", 2)
  }

  test("erro sem tradução mostra o tipo e a mensagem originais") {
    assertEquals(Erros.execucao(new IllegalStateException("detalhe")), "IllegalStateException: detalhe")
  }
}
