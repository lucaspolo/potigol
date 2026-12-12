package br.edu.ifrn.potigol

class TesteCasamentoPadroes extends ProgramaSuite {

  test("nome da cauda não altera o restante do caso") {
    val programa =
      """soma(l: Lista[Inteiro]): Inteiro = escolha l
        |  caso []   => 0
        |  caso r::s =>
        |    escreva "resto: {s}, r = {r}"
        |    r + soma(s)
        |fim
        |escreva soma([1, 2, 3])""".stripMargin
    assertEquals(executar(programa),
      "resto: [2, 3], r = 1\nresto: [3], r = 2\nresto: [], r = 3\n6")
  }

  test("vários elementos antes da cauda") {
    val programa =
      """escolha [1, 2, 3, 4]
        |  caso a::b::c => escreva "{a} {b} {c}"
        |fim""".stripMargin
    assertEquals(executar(programa), "1 2 [3, 4]")
  }

  test("cauda ignorada com _") {
    val programa =
      """escolha [1, 2]
        |  caso a::_ => escreva "a_b"
        |fim""".stripMargin
    assertEquals(executar(programa), "a_b")
  }

  test("cauda é uma Lista na guarda e em padrões de tupla") {
    val programa =
      """escolha ([1, 2], [3, 4, 5])
        |  caso (a::x, b::y) se y.tamanho > 1 => escreva "{x} {y} {y.cabeça}"
        |fim""".stripMargin
    assertEquals(executar(programa), "[2] [4, 5] 4")
  }

  test("lista menor que o padrão cai no próximo caso") {
    val programa =
      """escolha [1]
        |  caso a::b::c => escreva "dois ou mais"
        |  caso a::[]   => escreva "um"
        |fim""".stripMargin
    assertEquals(executar(programa), "um")
  }

  test("cauda é uma Lista no para") {
    val programa =
      """para a::b em [[1, 2], [3, 4]] faça
        |  escreva b
        |fim""".stripMargin
    assertEquals(executar(programa), "[2]\n[4]")
  }

  test("texto com @ no padrão") {
    val programa =
      """escolha "a@b"
        |  caso "a@b" => escreva "a casa"
        |fim""".stripMargin
    assertEquals(executar(programa), "a casa")
  }
}
