package com.twitter.util

class TesteEval extends munit.FunSuite {

  test("prepare compila sem executar e executa a cada chamada") {
    val propriedade = "potigol.teste.execucoes"
    System.setProperty(propriedade, "")
    val execute = new Eval(None).prepare(
      s"""System.setProperty("$propriedade", System.getProperty("$propriedade") + "x"); 42""")
    assertEquals(System.getProperty(propriedade), "")
    assertEquals(execute(), 42: Any)
    execute()
    assertEquals(System.getProperty(propriedade), "xx")
  }

  test("prepare falha se o código não compila") {
    val eval = new Eval(None)
    intercept[eval.CompilerException] { eval.prepare("naoExiste") }
  }
}
