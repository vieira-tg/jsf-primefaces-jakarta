package br.com.exemplo.crud.query;

import java.util.List;

/**
 * Resultado de uma página de consulta.
 *
 * @param itens itens da página atual
 * @param total total de registros que atendem aos filtros
 * @param <T>   tipo do DTO projetado
 */
public record ResultadoPagina<T>(List<T> itens, long total) {

    public ResultadoPagina {
        // Garante imutabilidade e evita devolver lista nula para a view.
        itens = itens == null ? List.of() : List.copyOf(itens);
    }
}
