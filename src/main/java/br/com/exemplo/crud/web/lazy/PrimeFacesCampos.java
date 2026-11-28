package br.com.exemplo.crud.web.lazy;

import java.util.Locale;

/**
 * Normalização de campos e valores recebidos do PrimeFaces.
 */
final class PrimeFacesCampos {

    private PrimeFacesCampos() {
        // Utilitário interno da camada lazy.
    }

    /**
     * Extrai o nome lógico do campo a partir de expressões como
     * {@code #{cliente.nome}} ou {@code cliente.nome}.
     */
    static String campo(String field) {
        if (field == null) {
            return "";
        }

        String valor = field.trim();

        // Remove a envoltória de EL, quando presente.
        if (valor.startsWith("#{") && valor.endsWith("}")) {
            valor = valor.substring(2, valor.length() - 1);
        }

        // Mantém apenas o último segmento (nome do atributo).
        int ponto = valor.lastIndexOf('.');
        if (ponto >= 0) {
            valor = valor.substring(ponto + 1);
        }

        return valor.trim();
    }

    /**
     * Converte o valor do filtro em texto não vazio.
     */
    static String texto(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().trim();
        return texto.isEmpty() ? null : texto;
    }

    /**
     * Converte o valor do filtro em booleano, aceitando Boolean ou texto.
     */
    static Boolean booleano(Object valor) {
        if (valor instanceof Boolean booleano) {
            return booleano;
        }
        if (valor == null) {
            return null;
        }

        String texto = valor.toString().trim().toLowerCase(Locale.ROOT);
        if ("true".equals(texto)) {
            return Boolean.TRUE;
        }
        if ("false".equals(texto)) {
            return Boolean.FALSE;
        }
        return null;
    }

    /**
     * Converte o valor do filtro em um enum, aceitando o próprio enum ou texto.
     */
    static <E extends Enum<E>> E enumero(Class<E> tipo, Object valor) {
        if (valor == null) {
            return null;
        }
        if (tipo.isInstance(valor)) {
            return tipo.cast(valor);
        }

        String texto = valor.toString().trim();
        if (texto.isEmpty()) {
            return null;
        }

        try {
            return Enum.valueOf(tipo, texto.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            // Valor inválido é ignorado; a allowlist da consulta também protege.
            return null;
        }
    }
}
