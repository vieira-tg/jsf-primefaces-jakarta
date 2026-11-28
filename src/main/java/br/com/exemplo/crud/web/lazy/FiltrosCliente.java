package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.query.FiltroCliente;

import org.primefaces.model.FilterMeta;

import java.util.Map;

/**
 * Traduz os filtros de coluna do PrimeFaces para o filtro de domínio.
 */
public final class FiltrosCliente {

    private FiltrosCliente() {
        // Utilitário de mapeamento.
    }

    /**
     * Converte o mapa de filtros da tabela em {@link FiltroCliente}.
     *
     * @param filterBy filtros enviados pelo dataTable
     * @return filtro de domínio, nunca nulo
     */
    public static FiltroCliente de(Map<String, FilterMeta> filterBy) {
        String nome = null;
        String documento = null;
        String cidade = null;
        String uf = null;
        String email = null;
        TipoPessoa tipoPessoa = null;
        Boolean ativo = null;

        // Percorre apenas os filtros preenchidos.
        if (filterBy != null) {
            for (FilterMeta meta : filterBy.values()) {
                if (meta == null || FilterMeta.isEmpty(meta.getFilterValue())) {
                    continue;
                }

                Object valor = meta.getFilterValue();

                // O campo vem como "nome", "cliente.nome" ou "#{cliente.nome}".
                switch (PrimeFacesCampos.campo(meta.getField())) {
                    case "nome" -> nome = PrimeFacesCampos.texto(valor);
                    case "documento" -> documento = PrimeFacesCampos.texto(valor);
                    case "cidade" -> cidade = PrimeFacesCampos.texto(valor);
                    case "uf" -> uf = PrimeFacesCampos.texto(valor);
                    case "email" -> email = PrimeFacesCampos.texto(valor);
                    case "tipoPessoa" -> tipoPessoa = PrimeFacesCampos.enumero(TipoPessoa.class, valor);
                    case "ativo" -> ativo = PrimeFacesCampos.booleano(valor);
                    default -> {
                        // Campo desconhecido é ignorado pela allowlist.
                    }
                }
            }
        }

        return new FiltroCliente(nome, documento, cidade, uf, email, tipoPessoa, ativo);
    }
}
