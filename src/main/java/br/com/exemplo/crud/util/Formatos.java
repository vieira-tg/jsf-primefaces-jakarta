package br.com.exemplo.crud.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatação de valores para exibição na camada de apresentação.
 */
public final class Formatos {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formatos() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Formata uma data no padrão brasileiro.
     *
     * @param data data a formatar
     * @return data no formato dd/MM/yyyy ou string vazia
     */
    public static String data(LocalDate data) {
        // Evita NullPointerException em registros antigos ou projeções nulas.
        if (data == null) {
            return "";
        }

        return DATA.format(data);
    }

    /**
     * Formata um valor monetário em reais.
     *
     * @param valor valor a formatar
     * @return valor no padrão R$ 0,00 ou string vazia
     */
    public static String moeda(BigDecimal valor) {
        // Valores nulos são exibidos como vazio, não como R$ 0,00.
        if (valor == null) {
            return "";
        }

        // NumberFormat não é thread-safe; cria uma instância por chamada.
        NumberFormat formato = NumberFormat.getCurrencyInstance(PT_BR);
        return formato.format(valor);
    }

    /**
     * Formata CPF/CNPJ para exibição.
     *
     * @param documento documento sem máscara
     * @return documento mascarado
     */
    public static String documento(String documento) {
        return CpfCnpjUtils.formatar(documento);
    }
}
