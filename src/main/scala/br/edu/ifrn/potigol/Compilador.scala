/*
 *  Potigol
 *  Copyright (C) 2015-2020  Leonardo Lucena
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

import scala.util.{ Failure, Success, Try }
import scala.util.control.NonFatal

import com.twitter.util.Eval

class Compilador(val debug: Boolean = false, wait: Boolean = false) {
  val NL = "\n"
  val SPACE = " "
  val COLON = ": "

  // O Eval escreve 'class ... {' e 'def apply() = {' antes do código
  private val LINHAS_DO_EVAL = 2

  def clean(): Unit = {
    val back = "\b" * 10
    val space = SPACE * 10
    print(back + space + back)
  }

  def executar(code: String, codigoPotigol: String, cor: Boolean = false,
               antes: String = "", depois: String = ""): String = {
    val c = (code.split(NL).take(2) ++ List(s"$$cor=$cor;") ++
      List(antes) ++ NL ++ code.split(NL).drop(2) ++ List(depois)).mkString(NL)
    if (debug) {
      //      imprimirCodigo(c)
      println(c)
      ""
    }
    else {
      avaliar(c) match {
        case Success(_) =>
          if (wait) clean()
          try novoEval(c).apply[String](c)
          catch {
            // Falta de memória e de pilha não são NonFatal, mas aqui vêm do programa
            case e @ (NonFatal(_) | _: VirtualMachineError) => mostrarErroExecucao(e, codigoPotigol, cor)
          }
        case Failure(f) =>
          if (wait) clean()
          println(codigoErro(c, f.getMessage, codigoPotigol, cor))
          ""
        case _ =>
          if (wait) clean()
          Console.err.println("erro")
          ""
      }
    }
  }

  private def novoEval(code: String): Eval = {
    val linhas = new Linhas(code)
    new Eval(None) {
      override protected def transformClass(classe: Array[Byte]): Array[Byte] =
        Linhas.traduza(classe, linha => linhas.linhaPotigol(linha - LINHAS_DO_EVAL))
    }
  }

  def avaliar(code: String): Try[Unit] = {
    Try {
      new Eval(None).check(code)
    }
  }

  def linhaErro(code: String): Int = {
    avaliar(code) match {
      case Success(_) => 0
      case Failure(f) =>
        val linhaScala = f.getMessage.split(COLON)(1).split(SPACE)(1).toInt
        val linhaPotigol = code.split('\n').take(linhaScala).reverse.toList.dropWhile {
          i: String => !i.contains("/*Codigo")
        }
        linhaPotigol.headOption.map { l => l.split(SPACE)(1).toInt }.getOrElse(1)
    }
  }

  def codigoErro(code: String, erro: String, codigoPotigol: String, cor: Boolean = false): String = {
    val partes = erro.split(COLON)
    if (partes.size > 2) {
      val err = partes(2)
      val linha = partes(1).split(SPACE)(1).toInt
      val linhaPotigol = new Linhas(code).linhaPotigol(linha)
      mensagemErro(Erros.traduzir(erro), linhaPotigol, codigoPotigol, cor)
    }
    else {
      ""
    }
  }

  def mostrarErroSintaxe(erro: ErroSintaxe, codigoPotigol: String, cor: Boolean): Unit = {
    if (wait) clean()
    println(mensagemErro(erro.getMessage, erro.getLinha, codigoPotigol, cor))
  }

  private def mostrarErroExecucao(erro: Throwable, codigoPotigol: String, cor: Boolean): String = {
    val msg = Erros.execucao(erro)
    println("*** Erro de execução ***")
    println(Linhas.emExecucao(erro.getStackTrace) match {
      case Some(linha) => mensagemErro(msg, linha, codigoPotigol, cor)
      case None        => msg
    })
    msg
  }

  private def mensagemErro(msg: String, linhaPotigol: Int, codigoPotigol: String, cor: Boolean): String = {
    imprimirCodigo(codigoPotigol.split(NL).toList
      .zipWithIndex.map { case (linha, numero) => if (cor && numero == linhaPotigol - 1) "\u001b[31m" + linha + "\u001b[37m" else linha }.slice(linhaPotigol - 3, linhaPotigol - 3 + 5).mkString(NL), Math.max(linhaPotigol - 3, 0))
    NL + msg + NL + "linha: " + linhaPotigol
  }

  def imprimirCodigo(code: String, inicio: Int = 0): Unit = {
    val linhas = code.split(NL)
    println()
    for { (linha, n) <- linhas.zipWithIndex } {
      val numero = n + 1 + inicio
      println(f"$numero%4d | $linha")
    }
  }
}

object Comp /*extends App*/ {
  new Compilador().executar("println(1+2)\nval a = readInt\nprintln(b)", "")
}
