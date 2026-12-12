package br.edu.ifrn.potigol;

/** Erro no programa Potigol encontrado antes de gerar o código Scala. */
public class ErroSintaxe extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int linha;
    private final int coluna;

    /** A linha e a coluna começam em 1. */
    public ErroSintaxe(final int linha, final int coluna, final String mensagem) {
        super(mensagem);
        this.linha = linha;
        this.coluna = coluna;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }
}
