package br.edu.ifrn.potigol

class TesteNumeros extends ProgramaSuite {

  private def limite(conta: String, resultado: Int, linha: Int) =
    s"Aviso na linha $linha: $conta passa do limite do Inteiro, e o resultado ficou $resultado.\n" +
      "Use InteiroGrande para números maiores que 2147483647."

  test("fatorial que não cabe em um Inteiro") {
    val programa =
      """fat(n: Inteiro): Inteiro =
        |  se n <= 1 então 1 senão n * fat(n - 1) fim
        |escreva fat(13)""".stripMargin
    assertEquals(executarComAvisos(programa), ("1932053504", limite("13 * 479001600", 1932053504, 2)))
  }

  for (
    (expressao, conta, resultado) <- List(
      ("2147483647 + a", "2147483647 + 1", Int.MinValue),
      ("-2147483647 - a - a", "-2147483648 - 1", Int.MaxValue),
      ("[2147483647, a].soma", "2147483647 + 1", Int.MinValue),
      ("[2147483647, a].mutável.soma", "2147483647 + 1", Int.MinValue),
      ("[2147483647, a].injete(0)(_ + _)", "2147483647 + 1", Int.MinValue))
  ) test(s"$expressao avisa") {
    assertEquals(executarComAvisos(s"a = 1\nescreva $expressao"), (resultado.toString, limite(conta, resultado, 2)))
  }

  test("variável que cresce em um laço avisa uma vez só") {
    val programa =
      """var x := 2147483000
        |para i de 1 até 100 faça
        |  x := x + 1000
        |fim""".stripMargin
    assertEquals(executarComAvisos(programa), ("", limite("2147483000 + 1000", -2147483296, 3)))
  }

  for ((conta, texto, resultado) <- List(("x + 1", "2147483647 + 1", Int.MinValue), ("x - 2", "-2147483648 - 2", 2147483646)))
    test(s"x := $conta em um enquanto avisa") {
      val inicio = if (resultado < 0) "2147483647" else "-2147483647 - 1"
      val programa =
        s"""var x := $inicio
           |var vezes := 0
           |enquanto vezes < 1 faça
           |  vezes := vezes + 1
           |  x := $conta
           |fim
           |escreva x""".stripMargin
      assertEquals(executarComAvisos(programa), (resultado.toString, limite(texto, resultado, 5)))
    }

  for (
    expressao <- List("2147483646 + a", "-2147483647 - a", "46340 * 46340", "[2147483646, a].soma",
      "2147483647.0 * 2", "\"a\" + \"b\"", "[1] + [2]")
  ) test(s"$expressao não avisa") {
    assertEquals(executarComAvisos(s"a = 1\nescreva $expressao")._2, "")
  }

  test("InteiroGrande não tem limite") {
    val programa =
      """fat(n: InteiroGrande): InteiroGrande = se n <= 1 então 1 senão n * fat(n - 1) fim
        |escreva fat(20)""".stripMargin
    assertEquals(executarComAvisos(programa), ("2432902008176640000", ""))
  }

  for (
    (funcao, entrada, valor, aviso) <- List(
      ("leia_inteiro", "12", "12", ""),
      ("leia_inteiro", " -12 ", "-12", ""),
      ("leia_inteiro", "", "0", ""),
      ("leia_inteiro", "abc", "0", "'abc' não é um número inteiro, e o valor lido foi 0."),
      ("leia_inteiro", "12abc", "12", "'12abc' não é um número inteiro, e o valor lido foi 12."),
      ("leia_inteiros(\" \")", "1 x 3", "[1, 0, 3]", "'x' não é um número inteiro, e o valor lido foi 0."),
      ("leia_inteiros(2)", "1 2", "[1, 2]", ""),
      ("leia_real", "1.5", "1.5", ""),
      ("leia_real", "2", "2.0", ""),
      ("leia_real", "", "0.0", ""),
      ("leia_real", "abc", "0.0", "'abc' não é um número real, e o valor lido foi 0.0."),
      ("leia_real", "1,5", "1.0",
        "'1,5' não é um número real, e o valor lido foi 1.0.\nUse ponto no lugar da vírgula."),
      ("leia_reais(\";\")", "1.5;x", "[1.5, 0.0]", "'x' não é um número real, e o valor lido foi 0.0."))
  ) test(s"$funcao com '$entrada'") {
    assertEquals(executarComAvisos(s"escreva $funcao", s"$entrada\n"),
      (valor, if (aviso.isEmpty) "" else s"Aviso na linha 1: $aviso"))
  }

  test("texto com número que não cabe em um Inteiro") {
    val saida = executar("escreva leia_inteiro", "99999999999\n")
    assert(saida.endsWith("O número 99999999999 não cabe em um Inteiro.\n" +
      "Os limites são -2147483648 e 2147483647.\nlinha: 1"), saida)
  }
}
