package br.edu.ifrn.potigol

class TesteMapa extends ProgramaSuite {

  private val idades = "idades = Mapa((\"Ana\", 20), (\"Beto\", 30), (\"Caio\", 25))\n"

  for (
    (expressao, resultado) <- List(
      "idades"                                        -> "{Ana: 20, Beto: 30, Caio: 25}",
      "idades[\"Beto\"]"                              -> "30",
      "idades.tamanho"                                -> "3",
      "idades.contém(\"Ana\")"                        -> "verdadeiro",
      "idades.contém(\"Davi\")"                       -> "falso",
      "idades.obtenha(\"Ana\", 0)"                    -> "20",
      "idades.obtenha(\"Davi\", 0)"                   -> "0",
      "idades.chaves"                                 -> "[Ana, Beto, Caio]",
      "idades.valores"                                -> "[20, 30, 25]",
      "idades.lista"                                  -> "[(Ana,20), (Beto,30), (Caio,25)]",
      "idades.atualize(\"Ana\", 21)"                  -> "{Ana: 21, Beto: 30, Caio: 25}",
      "idades.atualize(\"Davi\", 18)"                 -> "{Ana: 20, Beto: 30, Caio: 25, Davi: 18}",
      "idades.remova(\"Ana\")"                        -> "{Beto: 30, Caio: 25}",
      "idades + Mapa((\"Ana\", 1), (\"Davi\", 2))"    -> "{Ana: 1, Beto: 30, Caio: 25, Davi: 2}",
      "idades.selecione((nome, idade) => idade > 20)" -> "{Beto: 30, Caio: 25}",
      "idades.mapeie((nome, idade) => \"{nome}{idade}\")" -> "[Ana20, Beto30, Caio25]",
      "idades.qual_tipo"                              -> "Mapa",
      "idades == Mapa((\"Caio\", 25), (\"Beto\", 30), (\"Ana\", 20))" -> "verdadeiro",
      "idades == idades.remova(\"Ana\")"              -> "falso",
      "[(1, \"um\"), (2, \"dois\")].mapa"             -> "{1: um, 2: dois}",
      "Mapa.vazio(\"\", 0).atualize(\"a\", 1)"        -> "{a: 1}")
  ) test(expressao) {
    assertEquals(executar(idades + s"escreva $expressao"), resultado)
  }

  test("m[chave] := valor inclui e altera") {
    val programa =
      """var m: Mapa[Texto, Inteiro] := Mapa()
        |para letra em ["a", "b", "a"] faça
        |  m[letra] := m.obtenha(letra, 0) + 1
        |fim
        |escreva m""".stripMargin
    assertEquals(executar(programa), "{a: 2, b: 1}")
  }

  test("m[chave][posição] := valor altera a lista guardada no mapa") {
    assertEquals(executar("var m := Mapa((\"a\", [1, 2]))\nm[\"a\"][2] := 5\nescreva m"), "{a: [1, 5]}")
  }

  test("para percorre as chaves e os valores na ordem de inclusão") {
    val programa = idades +
      """para (nome, idade) em idades faça
        |  escreva "{nome} {idade}"
        |fim
        |escreva para (nome, idade) em idades se idade < 30 gere nome fim""".stripMargin
    assertEquals(executar(programa), "Ana 20\nBeto 30\nCaio 25\n[Ana, Caio]")
  }

  test("alterar não afeta o mapa original") {
    assertEquals(executar(idades + "outro = idades.atualize(\"Ana\", 1)\nescreva idades[\"Ana\"]"), "20")
  }

  test("chave que não existe") {
    val saida = executar(idades + "escreva idades[\"Davi\"]")
    assert(saida.endsWith("O mapa não tem a chave 'Davi'.\nlinha: 2"), saida)
  }
}
