package br.edu.ifrn.potigol

import java.nio.file.{ Files, Path }

import scala.jdk.CollectionConverters._
import scala.util.Using

class TesteLancador extends ScriptSuite {

  // Mostra cada argumento em uma linha e cria o arquivo de classes, como o Java faria
  private val mostraArgumentos =
    """for a in "$@"; do
      |  echo "$a"
      |  case "$a" in -XX:SharedArchiveFile=*) echo classes > "${a#*=}" ;; esac
      |done""".stripMargin

  private def instalar(raiz: Path, jar: String = "versão 1"): Unit = {
    javaFalso(raiz, mostraArgumentos)
    escrever(raiz.resolve("potigol/potigol.jar"), jar)
    val script = raiz.resolve("potigol/potigol")
    if (!Files.exists(script)) Files.copy(java.nio.file.Paths.get("jar/potigol"), script)
    script.toFile.setExecutable(true)
  }

  private def potigol(raiz: Path, argumentos: String*)(variaveis: (String, String)*): List[String] = {
    val cache = "XDG_CACHE_HOME" -> raiz.resolve("cache").toString
    val (codigo, saida) =
      rodar(raiz, raiz.resolve("potigol/potigol").toString +: argumentos: _*)(cache +: variaveis: _*)
    assertEquals(codigo, 0, saida)
    saida.linesIterator.toList
  }

  private def classesGuardadas(raiz: Path): List[Path] =
    Using.resource(Files.list(raiz.resolve("cache/potigol")))(_.iterator.asScala.toList)

  pasta.test("repassa os argumentos, inclusive com espaços") { raiz =>
    instalar(raiz)
    assertEquals(potigol(raiz, "-c", "meu programa.poti")().takeRight(4),
      List("-jar", raiz.toRealPath().resolve("potigol/potigol.jar").toString, "-c", "meu programa.poti"))
  }

  pasta.test("funciona por um link simbólico") { raiz =>
    instalar(raiz)
    val link = raiz.resolve("bin/potigol")
    Files.createSymbolicLink(link, raiz.resolve("potigol/potigol"))
    val (_, saida) = rodar(raiz, link.toString)("XDG_CACHE_HOME" -> raiz.resolve("cache").toString)
    assert(saida.endsWith(raiz.toRealPath().resolve("potigol/potigol.jar").toString), saida)
  }

  pasta.test("opções do Java da pessoa vêm depois das padrões, para prevalecer") { raiz =>
    instalar(raiz)
    val opcoes = potigol(raiz)("POTIGOL_JAVA_OPCOES" -> "-XX:TieredStopAtLevel=4 -Xss8m")
    assertEquals(opcoes.dropWhile(_ != "-XX:TieredStopAtLevel=1").take(3),
      List("-XX:TieredStopAtLevel=1", "-XX:TieredStopAtLevel=4", "-Xss8m"))
  }

  pasta.test("reaproveita o arquivo de classes enquanto o potigol.jar for o mesmo") { raiz =>
    instalar(raiz)
    potigol(raiz)()
    val antes = classesGuardadas(raiz)
    potigol(raiz)()
    assertEquals(antes.size, 1)
    assertEquals(classesGuardadas(raiz), antes)
  }

  pasta.test("troca o arquivo de classes quando o potigol.jar é atualizado") { raiz =>
    instalar(raiz)
    potigol(raiz)()
    val antes = classesGuardadas(raiz)
    instalar(raiz, "versão 2.0")
    potigol(raiz)()
    val depois = classesGuardadas(raiz)
    assertEquals(depois.size, 1)
    assertNotEquals(depois, antes)
  }
}
