package br.com.exemplo.crud.service;

/**
 * Exceção de regra de negócio com chave de mensagem para a camada de apresentação.
 *
 * <p>O serviço não conhece o bundle nem o {@code FacesContext}; devolve uma chave e o
 * bean traduz para o usuário.</p>
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String chaveMensagem;

    /**
     * Cria a exceção com a chave do bundle.
     *
     * @param chaveMensagem chave em {@code messages.properties}
     */
    public RegraNegocioException(String chaveMensagem) {
        super(chaveMensagem);
        this.chaveMensagem = chaveMensagem;
    }

    public String getChaveMensagem() {
        return chaveMensagem;
    }
}
