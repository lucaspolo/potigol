package br.edu.ifrn.potigol

import java.io.IOException

import scala.jdk.CollectionConverters._
import scala.tools.asm.ClassReader
import scala.util.control.NonFatal

import com.twitter.util.Eval

import br.edu.ifrn.potigol.parser.potigolParser._

/**
 * Executa um programa aos poucos. Cada entrada vira um objeto Scala, e as entradas
 * seguintes importam dele os nomes declarados.
 */
class Sessao {
  import Sessao._

  private var entradas = 0
  private var usos = List.empty[String]
  // De qual objeto vem cada nome; declarar de novo troca a origem
  private var origens = Map.empty[String, String]
  private var linhas = Map.empty[String, Linhas]

  private val eval = new Eval(None) {
    // As classes de uma entrada podem ser carregadas só quando outra as usa
    override protected def transformClass(classe: Array[Byte]): Array[Byte] = {
      val daEntrada = linhas(objetoDe(new ClassReader(classe).getClassName))
      Linhas.traduza(classe, linha => daEntrada.linhaPotigol(linha - LINHAS_ANTES))
    }
  }

  def execute(codigo: String): Resultado =
    try {
      val programa = analise(codigo)
      val instrucoes = programa.getInstrucoes.asScala.toList
      if (instrucoes.isEmpty) Valor(()) else execute(programa, instrucoes)
    } catch {
      case erro: ProgramaIncompleto => Incompleto(erro.getMessage)
      case erro: ErroSintaxe        => Erro(Some(erro.getLinha), erro.getMessage)
      case _: IOException           => Erro(None, "Não consegui ler o arquivo indicado no 'use'.")
    }

  private def execute(programa: Listener, instrucoes: List[InstContext]): Resultado = {
    entradas += 1
    val objeto = PREFIXO + entradas
    val corpo = codigoScala(programa, instrucoes)
    linhas += objeto -> new Linhas(corpo)
    try {
      eval.compile(s"$importacoes\nobject $objeto {\n$corpo\n}")
      Numeros.reinicie()
      val valor = valorDe(eval.findClass(objeto + "$"))
      // Só agora, porque uma entrada que falha não declara nada
      val declaracoes = instrucoes.flatMap(i => Option(i.decl))
      origens ++= declaracoes.flatMap(nomes).map(_ -> objeto)
      usos = (usos ++ declaracoes.flatMap(d => Option(d.decl_uso)).map(u => M.uso(u.STRING.getText))).distinct
      Valor(valor)
    } catch {
      case erro: eval.CompilerException =>
        Verificador.problemas(erro.messages, linhas(objeto)).headOption
          .fold(Erro(None, erro.getMessage))(problema => Erro(Some(problema.linha), problema.mensagem))
      case erro @ (NonFatal(_) | _: VirtualMachineError | _: LinkageError) =>
        val causa = Option(erro.getCause).filter(_ => erro.isInstanceOf[ExceptionInInitializerError]).getOrElse(erro)
        val quadro = causa.getStackTrace.find(_.getClassName.startsWith(PREFIXO))
        // A linha de uma função declarada em outra entrada não diz nada nesta
        Erro(quadro.filter(q => objetoDe(q.getClassName) == objeto).map(_.getLineNumber), Erros.execucao(causa))
    }
  }

  // Em uma linha só, para o corpo começar sempre depois de LINHAS_ANTES
  private def importacoes: String = {
    val declarados = origens.groupMap(_._2)(_._1).map {
      case (objeto, nomes) => s"import $objeto.${nomes.mkString("{", ", ", "}")}"
    }
    (M.prologo.replace("\n", " ") +: (usos ++ declarados)).mkString("; ")
  }

  private def codigoScala(programa: Listener, instrucoes: List[InstContext]): String = {
    val (anteriores, valor) = instrucoes.last match {
      case ultima if ultima.expr == null => (instrucoes, "()")
      case expressao                     => (instrucoes.init, s"{\n${programa.getCodigo(expressao)}\n}")
    }
    (anteriores.map(programa.getCodigo(_)) :+ s"val $VALOR: Any = $valor").mkString("\n")
  }

  private def valorDe(classe: Class[_]): Any =
    classe.getMethod(VALOR).invoke(classe.getField("MODULE$").get(null))
}

object Sessao {
  sealed trait Resultado
  /** A entrada terminou. O valor é () se ela não for uma expressão. */
  case class Valor(valor: Any) extends Resultado
  /** Faltam linhas para a entrada poder ser executada. */
  case class Incompleto(mensagem: String) extends Resultado
  case class Erro(linha: Option[Int], mensagem: String) extends Resultado

  // O mesmo das classes do Eval, que é como Linhas reconhece o código do programa
  private val PREFIXO = "Evaluator__"
  private val VALOR = "$valor"
  private val LINHAS_ANTES = 2

  /** Se o código é só o começo de uma instrução. */
  def incompleta(codigo: String): Boolean =
    try {
      analise(codigo)
      false
    } catch {
      case _: ProgramaIncompleto          => true
      case _: ErroSintaxe | _: IOException => false
    }

  private def analise(codigo: String): Listener =
    Principal.getListnerFromString(codigo.linesIterator.map(Principal.expandir(_)).mkString)

  private def objetoDe(classe: String): String = classe.takeWhile(_ != '$')

  private def nomes(declaracao: DeclContext): List[String] = {
    val ids = declaracao.getChild(0) match {
      case valor: Valor_simplesContext        => valor.id1.ID.asScala
      case valores: Valor_multiploContext     => valores.id2.ID.asScala
      case variavel: Decl_var_simplesContext  => variavel.id1.ID.asScala
      case variaveis: Decl_var_multiplaContext => variaveis.id2.ID.asScala
      case funcao: Def_funcaoContext          => List(funcao.assinatura.ID)
      case funcao: Def_funcao_corpoContext    => List(funcao.assinatura.ID)
      case tipo: AliasContext                 => List(tipo.ID)
      case tipo: ClasseContext                => List(tipo.ID)
      case tipo: InterfaceContext             => List(tipo.ID)
      case _                                  => Nil
    }
    ids.map(id => M.escapeID(id.getText)).toList
  }
}
