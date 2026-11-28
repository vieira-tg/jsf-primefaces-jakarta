package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.query.Ordenacao;

import org.primefaces.model.SortMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Traduz a ordenação multi-coluna do PrimeFaces para a lista de domínio.
 */
public final class Ordenacoes {

    private Ordenacoes() {
        // Utilitário de mapeamento.
    }

    /**
     * Converte o mapa de ordenação em uma lista ordenada por prioridade.
     *
     * @param sortBy ordenações enviadas pelo dataTable
     * @return lista de ordenações; vazia quando não há ordenação ativa
     */
    public static List<Ordenacao> de(Map<String, SortMeta> sortBy) {
        List<Ordenacao> resultado = new ArrayList<>();

        if (sortBy == null) {
            return resultado;
        }

        // Materializa as metas para ordenar explicitamente por prioridade.
        List<SortMeta> metas = new ArrayList<>(sortBy.values());
        metas.sort(Comparator.comparingInt(SortMeta::getPriority));

        for (SortMeta meta : metas) {
            if (meta == null || meta.getOrder() == null || meta.getOrder().isUnsorted()) {
                continue;
            }

            // Extrai apenas o nome do campo; a allowlist fica na consulta.
            String campo = PrimeFacesCampos.campo(meta.getField());
            if (!campo.isEmpty()) {
                resultado.add(new Ordenacao(campo, meta.getOrder().isAscending()));
            }
        }

        return resultado;
    }
}
