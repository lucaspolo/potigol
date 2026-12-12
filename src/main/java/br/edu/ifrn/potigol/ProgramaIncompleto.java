package br.edu.ifrn.potigol;

/** O programa terminou no meio de uma instrução, e mais linhas poderiam completá-lo. */
public class ProgramaIncompleto extends ErroSintaxe {
    private static final long serialVersionUID = 1L;

    public ProgramaIncompleto(final int linha, final int coluna, final String mensagem) {
        super(linha, coluna, mensagem);
    }
}
