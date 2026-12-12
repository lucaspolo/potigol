package br.edu.ifrn.potigol

class TesteAtualize extends ProgramaSuite {

  test("atualize usa a mesma posição que a[i]") {
    assertEquals(executar("a = [10, 20, 30]\nescreva a.atualize(1, 99)"), "[99, 20, 30]")
  }

  test("atualize com função") {
    assertEquals(executar("a = [10, 20, 30]\nescreva a.atualize(3, x => x + 1)"), "[10, 20, 31]")
  }

  test("atualize em lista mutável") {
    assertEquals(executar("a = [10, 20, 30].mutável\na.atualize(2, 0)\nescreva a"), "[10, 0, 30]")
  }

  test("posição negativa conta a partir do fim, como em a[-1]") {
    assertEquals(executar("a = [10, 20, 30]\nescreva a.atualize(-1, 99)"), "[10, 20, 99]")
  }

  test("a[i] := valor continua alterando a posição i") {
    assertEquals(executar("var a = [10, 20, 30]\na[1] := 7\na[-1] := 9\nescreva a"), "[7, 20, 9]")
  }

  test("a[i][j] := valor continua alterando a linha i e a coluna j") {
    assertEquals(executar("var m = [[1, 2], [3, 4]]\nm[2][1] := 9\nescreva m"), "[[1, 2], [9, 4]]")
  }
}
