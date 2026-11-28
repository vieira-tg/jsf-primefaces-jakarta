package br.com.exemplo.crud.entity;

/**
 * Tipo de pessoa do cliente fictício.
 */
public enum TipoPessoa {

    FISICA("tipoPessoa.fisica", 11),
    JURIDICA("tipoPessoa.juridica", 14);

    private final String chaveMensagem;
    private final int tamanhoDocumento;

    TipoPessoa(String chaveMensagem, int tamanhoDocumento) {
        this.chaveMensagem = chaveMensagem;
        this.tamanhoDocumento = tamanhoDocumento;
    }

    public String getChaveMensagem() {
        return chaveMensagem;
    }

    public int getTamanhoDocumento() {
        return tamanhoDocumento;
    }
}
