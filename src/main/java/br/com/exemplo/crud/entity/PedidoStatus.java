package br.com.exemplo.crud.entity;

/**
 * Situação fictícia de um pedido.
 */
public enum PedidoStatus {

    RASCUNHO("pedido.status.rascunho"),
    CONFIRMADO("pedido.status.confirmado"),
    ENVIADO("pedido.status.enviado"),
    ENTREGUE("pedido.status.entregue"),
    CANCELADO("pedido.status.cancelado");

    private final String chaveMensagem;

    PedidoStatus(String chaveMensagem) {
        this.chaveMensagem = chaveMensagem;
    }

    public String getChaveMensagem() {
        return chaveMensagem;
    }
}
