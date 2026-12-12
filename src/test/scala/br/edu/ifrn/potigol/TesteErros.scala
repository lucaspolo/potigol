package br.edu.ifrn.potigol

class TesteErros extends ProgramaSuite {

  for (
    (codigo, mensagem, linha) <- List(
      ("escreva x", "Valor 'x' não declarado.", 1),
      ("escreva soma(2, 3)", "Valor 'soma' não declarado.", 1),

      ("soma(a, b: Inteiro) = a + b\nsoma(2)",
        "A função 'soma' precisa de mais parâmetros.\nVocê esqueceu de fornecer o parâmetro 'b'.", 2),
      ("soma(a, b: Inteiro) = a + b\nsoma(1, 2, 3)", "A função 'soma' precisa de apenas 2 parâmetros.", 2),
      ("soma(a: Inteiro) = a + 2\nsoma(1, 2, 3)", "A função 'soma' precisa de apenas 1 parâmetro.", 2),
      ("soma() = 1 + 2\nsoma(1, 2, 3)", "A função 'soma' não tem parâmetros.", 2),

      ("soma(a, b: Intei) = a + b",
        "O tipo 'Intei' não existe.\nNão seria 'Inteiro', 'Real' ou 'Texto'?", 1),
      ("soma(lista: Lista) = lista",
        "'Lista' precisa do tipo.\nPoderia ser 'Lista[Inteiro]' ou 'Lista[Texto]'?", 1),
      ("soma(lista: Matriz) = lista",
        "'Matriz' precisa do tipo.\nPoderia ser 'Matriz[Inteiro]' ou 'Matriz[Texto]'?", 1),

      ("soma(a, b: Inteiro) = a + b\nsoma(\"2\", \"3\")",
        "Tipo errado.\nEu estava esperando um valor do tipo 'Inteiro'.", 2),
      ("tipo Pessoa\n  nome: Texto\nfim\nsoma(a: Pessoa) = a\nsoma(\"1\")",
        "Tipo errado.\nEu estava esperando um valor do tipo 'Pessoa'.", 5),
      ("tipo P\n  nome: Texto\nfim\nP(4)", "Tipo errado.\nEu estava esperando um valor do tipo 'Texto'.", 4),
      ("var a = 10\na := \"ok\"", "Tipo errado.\nEu estava esperando um valor do tipo 'Inteiro'.", 2),

      ("var a = 10\na = \"ok\"",
        "A variável 'a' já existe.\nSe quiser modificar o valor de 'a' use ':=' ao invés de '='.", 2),
      ("a = 10\na = \"ok\"", "O valor 'a' já foi declarado antes.\nUse outro nome.", 2),
      ("a = 10\na := \"ok\"", "'a' é um valor constante, não pode ser alterado.", 2),
      ("soma() = 10\nsoma := 20", "'soma' é um valor constante, não pode ser alterado.", 2),
      ("soma(a: Inteiro) = se a > 1 então 1 + soma(a - 1) senão 0 fim",
        "A função recursiva 'soma' precisa definir o tipo do valor de retorno.", 1),

      ("a = 4\na.maior", "Valores do tipo 'Inteiro' não possuem o método 'maior'.", 2),
      ("a = 1.2\na.maior", "Valores do tipo 'Real' não possuem o método 'maior'.", 2),
      ("a = \"\"\na.maior", "Valores do tipo 'Texto' não possuem o método 'maior'.", 2),
      ("a = verdadeiro\na.maior", "Valores do tipo 'Lógico' não possuem o método 'maior'.", 2),
      ("'a'.get(0)", "Valores do tipo 'Caractere' não possuem o método '[ ]'.", 1),
      ("tipo P\n  nome: Texto\nfim\nP(\"ok\").inverta",
        "Valores do tipo 'P' não possuem o método 'inverta'.", 4),

      ("a = [1, 2]\na.maior", "Valores do tipo 'Lista[Inteiro]' não possuem o método 'maior'.", 2),
      ("a = [[\"x\"]].mutável\na.maior", "Valores do tipo 'Vetor[Lista[Texto]]' não possuem o método 'maior'.", 2),
      ("var a = [1.5]\na := 2", "Tipo errado.\nEu estava esperando um valor do tipo 'Lista[Real]'.", 2),
      ("f(a: (Inteiro, Texto)) = a\nf(2)",
        "Tipo errado.\nEu estava esperando um valor do tipo '(Inteiro, Texto)'.", 2),
      ("a = 3\nescreva a[1]", "Valores do tipo 'Inteiro' não possuem o método '[ ]'.", 2),
      ("var a = 3\na[1] := 2", "Valores do tipo 'Inteiro' não possuem o método '[ ] :='.", 2),
      ("soma() = 10\nsoma() = 20", "Já existe uma função chamada 'soma'.\nUse outro nome.", 2),
      ("soma() = 10\nsoma = 20", "O nome 'soma' já foi declarado antes.\nUse outro nome.", 2),
      ("tipo P\n  nome: Texto\nfim\nP(\"ok\", 4)",
        "Você forneceu mais parâmetros do que o necessário.\nColoque apenas 1.", 4),
      ("f = a => a + 1",
        "Não consegui descobrir o tipo dos parâmetros da função.\nInforme o tipo, como em (a: Inteiro) => a + 1", 1),

      ("f(m: Mapa) = m", "'Mapa' precisa dos tipos da chave e do valor.\nPoderia ser 'Mapa[Texto, Inteiro]'?", 1),
      ("f(m: Mapa[Texto]) = m",
        "'Mapa' precisa dos tipos da chave e do valor.\nPoderia ser 'Mapa[Texto, Inteiro]'?", 1),
      ("m = Mapa(\"Ana\", 20)",
        "Cada item de um Mapa é um par com a chave e o valor.\nPoderia ser Mapa((\"Ana\", 20), (\"Beto\", 30))?", 1),
      ("var m := Mapa()\nm[\"a\"] := 1",
        "Não consegui descobrir o tipo do que será guardado.\nInforme o tipo ao declarar, como em: var a: Lista[Inteiro] := []", 2),
      ("var a := []\na := 1 :: a",
        "Não consegui descobrir o tipo do que será guardado.\nInforme o tipo ao declarar, como em: var a: Lista[Inteiro] := []", 2),
      ("m = Mapa((\"a\", 1))\nm.maior",
        "Valores do tipo 'Mapa[Texto,Inteiro]' não possuem o método 'maior'.", 2),
      ("x = x + 1",
        "O valor 'x' foi usado na própria declaração.\nPara mudar o valor de uma variável use ':=' ao invés de '='.", 1),
      ("var x := x + 1",
        "O valor 'x' foi usado na própria declaração.\nPara mudar o valor de uma variável use ':=' ao invés de '='.", 1),
      ("b = a + 1\na = 2", "O valor 'a' foi usado antes de ser declarado.", 1),
      ("f(a: Inteiro) = a\nescreva f", "A função 'f' precisa dos parâmetros, como em f(...).", 2),

      ("escreva [\"a\"].soma", "Não dá para somar valores do tipo 'Texto'.", 1),
      ("tipo P\n  nome: Texto\nfim\nescreva [P(\"a\")].máximo", "Valores do tipo 'P' não têm uma ordem definida.", 4))
  ) test(codigo.replaceAll("\\s*\n\\s*", "; ")) {
    val saida = executar(codigo)
    assert(saida.endsWith(s"\n$mensagem\nlinha: $linha"), saida)
  }
}
