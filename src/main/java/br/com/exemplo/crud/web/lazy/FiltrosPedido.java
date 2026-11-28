package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.entity.PedidoStatus;
import br.com.exemplo.crud.query.FiltroPedido;

import org.primefaces.model.FilterMeta;

import java.util.Map;

/**
 * Traduz os filtros de coluna da tabela de pedidos para o filtro de domínio.
 */
public final class FiltrosPedido {

    private FiltrosPedido() {
        // Utilitário de mapeamento.
    }

    /**
     * Converte o mapa de filtros da tabela em {@link FiltroPedido}.
     *
     * @param filterBy filtros enviados pelo dataTable
     * @return filtro de domínio, nunca nulo
     */
    public static FiltroPedido de(Map<String, FilterMeta> filterBy) {
        String numero = null;
        String clienteNome = null;
        PedidoStatus status = null;

        // Percorre apenas os filtros preenchidos.
        if (filterBy != null) {
            for (FilterMeta meta : filterBy.values()) {
                if (meta == null || FilterMeta.isEmpty(meta.getFilterValue())) {
                    continue;
                }

                Object valor = meta.getFilterValue();

                // O campo pode vir como "numero" ou "#{pedido.numero}".
                switch (PrimeFacesCampos.campo(meta.getField())) {
                    case "numero" -> numero = PrimeFacesCampos.texto(valor);
                    case "clienteNome" -> clienteNome = PrimeFacesCampos.texto(valor);
                    case "status" -> status = PrimeFacesCampos.enumero(PedidoStatus.class, valor);
                    default -> {
                        // Campo desconhecido é ignorado pela allowlist.
                    }
                }
            }
        }

        return new FiltroPedido(numero, clienteNome, status);
    }
}
