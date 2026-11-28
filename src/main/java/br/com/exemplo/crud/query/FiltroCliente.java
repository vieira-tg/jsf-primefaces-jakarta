package br.com.exemplo.crud.query;

import br.com.exemplo.crud.entity.TipoPessoa;

/**
 * Filtros de coluna da listagem de clientes, já traduzidos para valores de domínio.
 */
public record FiltroCliente(
        String nome,
        String documento,
        String cidade,
        String uf,
        String email,
        TipoPessoa tipoPessoa,
        Boolean ativo) {

    /**
     * Filtro sem nenhum critério.
     *
     * @return filtro vazio
     */
    public static FiltroCliente vazio() {
        return new FiltroCliente(null, null, null, null, null, null, null);
    }
}
