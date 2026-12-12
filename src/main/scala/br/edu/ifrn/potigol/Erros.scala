/*
 *  Potigol
 *  Copyright (C) 2015-2018 by Leonardo Lucena
 *
 *  This program is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2 of the License, or
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License along
 *  with this program; if not, write to the Free Software Foundation, Inc.,
 *  51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
 */

/**
 *   _____      _   _             _
 *  |  __ \    | | (_)           | |
 *  | |__) |__ | |_ _  __ _  ___ | |
 *  |  ___/ _ \| __| |/ _` |/ _ \| |
 *  | |  | (_) | |_| | (_| | (_) | |
 *  |_|   \___/ \__|_|\__, |\___/|_|
 *                     __/ |
 *                    |___/
 *
 * @author Leonardo Lucena (leonardo.lucena@ifrn.edu.br)
 */

package br.edu.ifrn.potigol
import java.io.FileNotFoundException

import scala.util.matching.Regex

object Erros {

  private[this] object C {
    val Char = "Char"
    val String = "String"
    val Int = "Int"
    val Boolean = "Boolean"
    val Double = "Double"
    val Inteiro = "Inteiro"
    val Real = "Real"
    val Texto = "Texto"
    val Logico = "Lógico"
    val Caractere = "Caractere"
  }

  private[this] object Erro {
    val naoDeclarado: Regex = "not found: value (\\S+).*".r
    val parametroAusente: Regex = "not enough arguments for method (\\S+)\\:.+Unspecified value parameter (\\S).*".r
    val parametrosAusentes: Regex = "not enough arguments for method (\\S+)\\:.+Unspecified value parameters (.+)\\..*".r
    val parametroMais: Regex = "too many arguments \\(.+expected (.+)\\) for method (\\S+)\\:.+\\Z.*".r
    val parametroZero: Regex = "no arguments allowed for nullary method (\\S+)\\:.*".r
    val tipoIndefinido: Regex = "not found: type (\\S+).*".r
    val tipoDiferente: Regex = "type mismatch.+required: ([^|]+?) +\\|.*".r
    val parametroTipo: Regex = "(?:type|class) (\\S+) takes type parameters .*".r
    val naoSoma: Regex = "could not find implicit value for parameter num: Numeric\\[(.+?)\\] +\\|.*".r
    val semOrdem: Regex = "could not find implicit value for parameter ord: Ordering\\[(.+?)\\] +\\|.*".r
    val mapaSemTipos: Regex = "(?:(?:type|class) Mapa takes type parameters|wrong number of type arguments for Mapa).*".r
    val variavelJaExiste: Regex = "(\\S+) is already defined as variable .+".r
    val alterarValorConstante: Regex = "reassignment to val \\| (\\S+).*".r
    val valorJaDeclarado: Regex = "(\\S+) is already defined as value.*".r
    val funcaoJaDefinida: Regex = "method (\\S+) is defined twice.*".r
    val valorJaDefinido: Regex = "(?:value|variable) (\\S+) is defined twice.*".r
    val parametroSemTipo: Regex = "missing parameter type.*".r
    val funcaoRecursivaSemTipo: Regex = "recursive method (\\S+) needs result type.*".r
    val valorRecursivo: Regex = "recursive (?:value|variable) (\\S+) needs type.*".r
    val usadoAntes: Regex = "forward reference to \\w+ (\\S+) defined on line .*".r
    val funcaoSemParametros: Regex = "missing argument list for method (\\S+).*".r
    val matrizNaoDeclarada: Regex = "value (?:get|update) is not (\\S+) member of.*".r
    val metodoNaoExiste: Regex = "value (\\S+) is not a member of (\\S+) .*".r
    val semParametros: Regex = "(.+) does not take parameters.*".r
    val divisaoTipoErrado: Regex = "overloaded method value.*".r
  }

  private[this] object Msg {
    def valorNaoDeclarado(a: String): String = s"Valor '$a' não declarado."
    def tipoNaoPossuiMetodo(tipo: String, a: String): String =
      s"Valores do tipo '$tipo' não possuem o método '$a'."
    def tipoErrado(a: String): String =
      s"Tipo errado.\nEu estava esperando um valor do tipo '$a'."
    def faltaParametro(a: String, b: String): String =
      s"A função '$a' precisa de mais parâmetros.\nVocê esqueceu de fornecer o parâmetro '$b'."
    def faltaParametros(a: String, b: String): String =
      s"A função '$a' precisa de mais parâmetros.\nVocê esqueceu de fornecer os parâmetros ${b.split(", ").mkString("'", "', '","'")}."
    def parametrosMais(n: Int): String =
      s"Você forneceu mais parâmetros do que o necessário.\nColoque apenas $n."
    def parametroZero(a: String): String = s"A função '$a' não tem parâmetros."
    def semParametros(a: String): String = s"um valor $a não deve ter parametros."
  }

  private[this] val pacotes: Regex = """\bbr\.edu\.ifrn\.potigol\.(?:(?:Potigolutil|Matematica)\.)?|\bEvaluator__\d+\.""".r
  private[this] val tipos = Map(
    C.Int -> C.Inteiro, C.Double -> C.Real, C.String -> C.Texto, C.Boolean -> C.Logico,
    C.Char -> C.Caractere, "BigInt" -> "InteiroGrande", "Unit" -> "Nada")
  private[this] val tipoScala: Regex = tipos.keys.mkString("\\b(", "|", ")\\b").r

  private[this] def tipo(nome: String): String = tipoScala.replaceAllIn(nome, m => tipos(m.matched))

  // Métodos que o código gerado chama no lugar do que a pessoa escreveu
  private[this] def metodo(nome: String): String = nome match {
    case "get"      => "[ ]"
    case "atualize" => "[ ] :="
    case _          => nome
  }

  private[this] def mensagens(s: String): String = {

    val erro = pacotes.replaceAllIn(s.replace("\n", " | "), "")
    erro match {
      case Erro.naoDeclarado(a) => Msg.valorNaoDeclarado(a)
      case Erro.parametroAusente(a, b) => Msg.faltaParametro(a, b)
      case Erro.parametrosAusentes(a, b) => Msg.faltaParametros(a, b)
      case Erro.parametroMais(b, "apply") => Msg.parametrosMais(b.toInt)
      case Erro.parametroMais("0", a) => s"A função '$a' não precisa de parâmetro."
      case Erro.parametroMais("1", a) => s"A função '$a' precisa de apenas 1 parâmetro."
      case Erro.parametroMais(b, a) => s"A função '$a' precisa de apenas $b parâmetros."
      case Erro.parametroZero(a) => Msg.parametroZero(a)
      case Erro.tipoIndefinido(a) => s"O tipo '$a' não existe.\nNão seria 'Inteiro', 'Real' ou 'Texto'?"
      case Erro.tipoDiferente(a) if a.matches(".*\\bNothing\\b.*") =>
        "Não consegui descobrir o tipo do que será guardado.\nInforme o tipo ao declarar, como em: var a: Lista[Inteiro] := []"
      case Erro.tipoDiferente("(?, ?)") =>
        "Cada item de um Mapa é um par com a chave e o valor.\nPoderia ser Mapa((\"Ana\", 20), (\"Beto\", 30))?"
      case Erro.tipoDiferente(a) => Msg.tipoErrado(tipo(a))
      case Erro.naoSoma(a) => s"Não dá para somar valores do tipo '${tipo(a)}'."
      case Erro.semOrdem(a) => s"Valores do tipo '${tipo(a)}' não têm uma ordem definida."
      case Erro.mapaSemTipos() =>
        "'Mapa' precisa dos tipos da chave e do valor.\nPoderia ser 'Mapa[Texto, Inteiro]'?"
      case Erro.parametroTipo(a) => s"'$a' precisa do tipo.\nPoderia ser '$a[Inteiro]' ou '$a[Texto]'?"
      case Erro.variavelJaExiste(a) => s"A variável '$a' já existe.\nSe quiser modificar o valor de '$a' use ':=' ao invés de '='."
      case Erro.alterarValorConstante(a) => s"'$a' é um valor constante, não pode ser alterado."
      case Erro.valorJaDeclarado(a) => s"O valor '$a' já foi declarado antes.\nUse outro nome."
      case Erro.funcaoJaDefinida(a) => s"Já existe uma função chamada '$a'.\nUse outro nome."
      case Erro.valorJaDefinido(a) => s"O nome '$a' já foi declarado antes.\nUse outro nome."
      case Erro.parametroSemTipo() => "Não consegui descobrir o tipo dos parâmetros da função.\nInforme o tipo, como em (a: Inteiro) => a + 1"
      case Erro.funcaoRecursivaSemTipo(a) => s"A função recursiva '$a' precisa definir o tipo do valor de retorno."
      case Erro.valorRecursivo(a) =>
        s"O valor '$a' foi usado na própria declaração.\nPara mudar o valor de uma variável use ':=' ao invés de '='."
      case Erro.usadoAntes(a) => s"O valor '$a' foi usado antes de ser declarado."
      case Erro.funcaoSemParametros(a) => s"A função '$a' precisa dos parâmetros, como em $a(...)."
      case Erro.metodoNaoExiste(a, b) => Msg.tipoNaoPossuiMetodo(tipo(b), metodo(a))
      case Erro.matrizNaoDeclarada(a) => s"A variável '$a' não é uma Lista mutável."
      case Erro.semParametros(a) => Msg.semParametros(tipo(a))
      case Erro.divisaoTipoErrado() => Msg.tipoErrado(C.Real)
      case _ => "ERRO: " + erro
    }
  }
  def traduzir(texto: String): String = {
    val inicio = texto.indexOf("error:", 0)
    val s = texto.drop(inicio).split('^')(0).split(": ", 3).drop(1)(1)
    mensagens(s)
  }

  def texto(erro: String): String = {
    traduzir(erro)
  }

  private[this] val numeroInvalido: Regex = """(?s)For input string: "(.*)".*""".r

  def execucao(erro: Throwable): String = erro match {
    case ErroExecucao(mensagem) => mensagem
    case e: ArithmeticException if String.valueOf(e.getMessage).contains("zero") => "Divisão por zero."
    // A mensagem do MatchError termina com ' (of class ...)'
    case e: MatchError =>
      s"Nenhum 'caso' do 'escolha' serve para o valor ${e.getMessage.split(""" \(of class """).head}."
    case _: StackOverflowError =>
      "Uma função chamou a si mesma vezes demais.\nSerá que falta o caso em que ela para?"
    case _: OutOfMemoryError => "O programa precisou de mais memória do que a disponível."
    case _: NullPointerException => "Um valor 'nulo' foi usado como se existisse."
    // Também cobre falta de permissão; o motivo vem entre parênteses, no idioma do sistema
    case e: FileNotFoundException => s"Não consegui abrir o arquivo '${e.getMessage.split(" \\(").head}'."
    case e: NumberFormatException => e.getMessage match {
      case numeroInvalido(valor) => s"'$valor' não é um número válido."
      case _                     => "Valor não é um número válido."
    }
    case _ => s"${erro.getClass.getSimpleName}: ${erro.getLocalizedMessage}"
  }
}
