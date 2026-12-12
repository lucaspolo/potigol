package br.edu.ifrn.potigol

import java.io.File
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{ Files, Path }

import scala.io.Source

/**
 * Base dos testes de scripts. Um 'java' falso no começo do PATH evita depender do
 * potigol.jar, que só existe depois do assembly.
 */
abstract class ScriptSuite extends munit.FunSuite {

  override def munitIgnore: Boolean = File.separatorChar != '/'

  val pasta: FunFixture[Path] = FunFixture[Path](
    setup = _ => Files.createTempDirectory("script com espaço"),
    teardown = raiz => apagar(raiz.toFile))

  private def apagar(arquivo: File): Unit = {
    Option(arquivo.listFiles).foreach(_.foreach(apagar))
    arquivo.delete()
  }

  def escrever(arquivo: Path, conteudo: String): Path = {
    Files.createDirectories(arquivo.getParent)
    Files.write(arquivo, conteudo.getBytes(UTF_8))
  }

  def javaFalso(raiz: Path, corpo: String): Unit =
    escrever(raiz.resolve("bin/java"), s"#!/bin/bash\n$corpo\n").toFile.setExecutable(true)

  /** Devolve o código de saída e tudo que o script imprimiu. */
  def rodar(raiz: Path, comando: String*)(variaveis: (String, String)*): (Int, String) = {
    val processo = new ProcessBuilder(comando: _*).redirectErrorStream(true)
    val ambiente = processo.environment
    ambiente.put("PATH", s"${raiz.resolve("bin")}:${ambiente.get("PATH")}")
    variaveis.foreach { case (nome, valor) => ambiente.put(nome, valor) }
    val execucao = processo.start()
    execucao.getOutputStream.close()
    val saida = Source.fromInputStream(execucao.getInputStream, "UTF-8").mkString
    (execucao.waitFor(), saida.trim)
  }
}
