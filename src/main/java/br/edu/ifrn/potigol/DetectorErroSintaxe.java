package br.edu.ifrn.potigol;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.misc.Interval;

import br.edu.ifrn.potigol.parser.potigolLexer;

/**
 * Interrompe a análise no primeiro erro, lançando ErroSintaxe. Os erros
 * seguintes costumam ser consequência do primeiro.
 */
public class DetectorErroSintaxe extends BaseErrorListener {

    @Override
    public void syntaxError(final Recognizer<?, ?> recognizer,
            final Object offendingSymbol, final int line,
            final int charPositionInLine, final String msg,
            final RecognitionException e) {
        if (offendingSymbol instanceof Token) {
            throw erro((Parser) recognizer, (Token) offendingSymbol);
        }
        throw new ErroSintaxe(line, charPositionInLine + 1, "Eu não reconheço o símbolo '"
                + simbolo((potigolLexer) recognizer) + "'.");
    }

    /** Falha se sobrou algum token que a gramática não conseguiu consumir. */
    public void verificarFim(final Parser parser) {
        final Token token = parser.getCurrentToken();
        if (token.getType() != Token.EOF) {
            throw erro(parser, token);
        }
    }

    private static ErroSintaxe erro(final Parser parser, final Token token) {
        if (token.getType() != Token.EOF) {
            return erro(token,
                    "Eu não esperava encontrar '" + token.getText() + "' aqui.");
        }
        String mensagem = "O programa terminou antes do esperado.";
        if (esperaFim(parser)) {
            mensagem += "\nSerá que falta um 'fim'?";
        }
        final Token ultimo = ultimoToken(parser.getInputStream(), token);
        return new ProgramaIncompleto(ultimo.getLine(), ultimo.getCharPositionInLine() + 1, mensagem);
    }

    private static ErroSintaxe erro(final Token token, final String mensagem) {
        return new ErroSintaxe(token.getLine(), token.getCharPositionInLine() + 1, mensagem);
    }

    private static boolean esperaFim(final Parser parser) {
        return parser.getExpectedTokens().toList().stream()
                .anyMatch(tipo -> "'fim'".equals(parser.getVocabulary().getLiteralName(tipo)));
    }

    // O fim do arquivo fica depois da última linha, que pode ser só comentário
    private static Token ultimoToken(final TokenStream tokens, final Token eof) {
        int i = eof.getTokenIndex() - 1;
        while (i >= 0 && tokens.get(i).getChannel() != Token.DEFAULT_CHANNEL) {
            i--;
        }
        return i >= 0 ? tokens.get(i) : eof;
    }

    private static String simbolo(final potigolLexer lexer) {
        final CharStream input = lexer.getInputStream();
        final int inicio = lexer._tokenStartCharIndex;
        return input.getText(Interval.of(inicio, inicio));
    }
}
