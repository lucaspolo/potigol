# Linguagem Potigol

[![Join the chat at https://gitter.im/potigol/Potigol](https://badges.gitter.im/Join%20Chat.svg)](https://gitter.im/potigol/Potigol?utm_source=badge&utm_medium=badge&utm_campaign=pr-badge&utm_content=badge)
[![Follow us](https://img.shields.io/twitter/follow/potigol.svg?style=social)](http://twitter.com/potigol)
[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.53192.svg)](https://doi.org/10.5281/zenodo.53192)

**IDE online**👉 [![Execute direto no GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/potigol/potigol-codespace?quickstart=1)

 > Linguagem de Programação moderna para iniciantes


## Documentação
  - [Documentação](https://potigol.github.io)
  - [Problemas de programação resolvidos usando a Linguagem Potigol](https://potigol.github.io/uoj-potigol) (Mais de 800 exemplos)


## Características
  - Sintaxe simples
  - Palavras-chave em português
  - Tipagem estática e forte
  - Inferência de tipos
  - Multiparadigma
  - Encoraja a programação funcional

![Editor](https://cloud.githubusercontent.com/assets/303460/8604675/7180d638-2656-11e5-9239-90d29628d9d0.png)

## Como usar:
  - Baixe a versão mais recente do Potigol https://github.com/potigol/Potigol/releases
  - Descompacte o arquivo

  - Para executar um programa em Potigol digite no prompt do terminal, na pasta do Potigol

  ````./potigol arquivo.poti```` no Linux e no macOS, ou ````potigol arquivo.poti```` no Windows

  - Se preferir chamar o Java diretamente: ````java -jar potigol.jar arquivo.poti````

O comando ````potigol```` começa mais rápido a partir da segunda execução, porque guarda as classes
já carregadas. Ele precisa do Java 21 ou mais novo. Para passar opções ao Java use a variável
````POTIGOL_JAVA_OPCOES````. Um programa que calcula por muito tempo, por exemplo, pode terminar antes
com ````-XX:TieredStopAtLevel=4````.

Exemplos: https://github.com/potigol/Potigol/wiki/jogos

## Modo interativo

O comando ````potigol```` sem um arquivo executa cada instrução logo depois de digitada e mostra o valor das
expressões:

```
potigol> a = 10
potigol> a * 2
20
potigol> dobro(n: Inteiro)
       |   n * 2
       | fim
potigol> dobro(a) + 1
21
```

As setas para cima e para baixo trazem as instruções anteriores, inclusive as de várias linhas, que podem ser
editadas e executadas de novo. Ctrl+C desiste do que está sendo digitado. O histórico fica no arquivo
````.potigol_historico````, na pasta do usuário, e continua disponível na próxima vez.

Digite ````:ajuda```` para ver os comandos e ````:sair```` para terminar.

## Verificar sem executar

````potigol --verificar arquivo.poti```` mostra todos os erros do programa sem executá-lo. Com ````-```` no
lugar do arquivo, o programa é lido da entrada padrão. O código de saída é 0 se não há erros, 1 se há e 2 se
não foi possível ler o programa.

Para editores e outras ferramentas, ````--verificar --json```` escreve os erros em JSON. A coluna só aparece
nos erros de sintaxe:

```json
{"problemas": [{"linha": 2, "coluna": 10, "mensagem": "Eu n\u00e3o esperava encontrar ')' aqui."}]}
```

## Números

Um `Inteiro` vai de -2147483648 a 2147483647. Quando uma conta passa desse limite o programa continua, mas
o Potigol avisa a linha na saída de erros. Para números maiores use `InteiroGrande`.

O mesmo vale para `leia_inteiro` e `leia_real` quando o que foi digitado não é um número: o valor lido é 0,
ou o número que houver no início do texto, e aparece um aviso.

## Listas

Além de `mapeie`, `selecione`, `ordene` e `injete`, as listas têm operações prontas para os casos mais comuns:

| Operação | Resultado para `a = [3, 1, 2, 3]` |
|---|---|
| `a.soma` | `9` |
| `a.máximo`, `a.mínimo` | `3` e `1` |
| `a.únicos` | `[3, 1, 2]` |
| `a.conte(x => x > 1)` | `3` |
| `a.agrupe(x => x mod 2)` | `{1: [3, 1, 3], 0: [2]}` |

## Mapas

Um `Mapa` associa chaves a valores. Assim como as listas, ele é imutável: `m[chave] := valor` guarda em
`m` um novo mapa.

```
var idades := Mapa(("Ana", 20), ("Beto", 30))
idades["Caio"] := 25

escreva idades["Ana"]              # 20
escreva idades.obtenha("Davi", 0)  # 0, porque "Davi" não está no mapa

para (nome, idade) em idades faça
  escreva "{nome}: {idade}"
fim
```

| Operação | Resultado |
|---|---|
| `m.tamanho`, `m.contém(chave)` | Quantidade de chaves e se a chave existe |
| `m.chaves`, `m.valores`, `m.lista` | Listas com as chaves, os valores e os pares |
| `m.atualize(chave, valor)`, `m.remova(chave)`, `m + outro` | Novo mapa |
| `m.selecione((c, v) => ...)`, `m.mapeie((c, v) => ...)` | Novo mapa e nova lista |
| `[("a", 1), ("b", 2)].mapa` | Mapa a partir de uma lista de pares |

Para começar vazio, informe os tipos: `var m: Mapa[Texto, Inteiro] := Mapa()`.

## Conjuntos

Um `Conjunto` guarda valores sem repetição.

```
a = Conjunto(1, 2, 3, 2)   # {1, 2, 3}
b = [3, 4].conjunto        # {3, 4}

escreva a.união(b)         # {1, 2, 3, 4}
escreva a.interseção(b)    # {3}
escreva a.diferença(b)     # {1, 2}
escreva a.contém(2)        # verdadeiro
```

Também há `insira`, `remova`, `selecione`, `mapeie`, `tamanho` e `lista`.

## Editores de Código

Editores de código para Potigol:

  - [x] [Plugin (potigol/potigol-language)](https://marketplace.visualstudio.com/items?itemName=Potigol.potigol-language) para o [VSCode](https://code.visualstudio.com/)
  - [x] [Plugin](https://github.com/potigol/language-potigol) para o [Atom](https://atom.io)
  - [x] [Plugin](https://github.com/nfischer/vim-potigol) para o [Vim](http://www.vim.org/)
  - [x] [Editor Potigol](https://github.com/potigol/EditorPotigol) (já incluso na versão executável de Potigol)
  - [x] [JCEditor](https://github.com/crhenr/JCEditor)
  - [x] [Plugin (potigol/PotigolAce)](https://github.com/potigol/PotigolAce) para o Ace Editor
  - [x] [Plugin (nelson-ion/potigol_codemirror)](https://github.com/nelson-ion/potigol_codemirror) para o CodeMirror

<br/>

# Instalação

Veja o passo a passo de como instalar o Potigol em sistemas Windows e Linux

## LINUX

  - Baixe a versão mais nova do Potigol: https://github.com/potigol/Potigol/releases
  - Copie a pasta Potigol para o local adequado
  - Crie um link para o comando em uma pasta do PATH:

>   ````sudo ln -s [caminho até a pasta do potigol]/potigol /usr/local/bin/potigol````

## Compilação

Para compilar siga as instruções em [compilação.md](https://github.com/potigol/Potigol/blob/master/compilacao.md)
