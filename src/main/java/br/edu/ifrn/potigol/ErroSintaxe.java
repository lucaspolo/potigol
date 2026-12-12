package br.edu.ifrn.potigol;

/** Erro no programa Potigol encontrado antes de gerar o código Scala. */
public class ErroSintaxe extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int linha;

    public ErroSintaxe(final int linha, final String mensagem) {
        super(mensagem);
        this.linha = linha;
    }

    public int getLinha() {
        return linha;
    }
}
