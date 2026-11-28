package br.com.exemplo.crud.query;

import br.com.exemplo.crud.entity.PedidoStatus;

/**
 * Filtros de coluna da listagem de pedidos.
 */
public record FiltroPedido(
        String numero,
        String clienteNome,
        PedidoStatus status) {

    /**
     * Filtro sem nenhum critério.
     *
     * @return filtro vazio
     */
    public static FiltroPedido vazio() {
        return new FiltroPedido(null, null, null);
    }
}
