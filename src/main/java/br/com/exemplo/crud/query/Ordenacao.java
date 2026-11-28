package br.com.exemplo.crud.query;

/**
 * Ordenação de uma coluna, já validada contra a allowlist da consulta.
 *
 * <p>A API Criteria do Jakarta Persistence 3.1 não expõe NULLS FIRST/LAST de forma
 * portável; o posicionamento de nulos segue o banco (no PostgreSQL, NULLS LAST em ASC
 * e NULLS FIRST em DESC). O desempate por id garante páginas estáveis.</p>
 *
 * @param campo      nome lógico do campo
 * @param ascendente {@code true} para ASC, {@code false} para DESC
 */
public record Ordenacao(String campo, boolean ascendente) {
}
