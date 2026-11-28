package br.com.exemplo.crud.util;

/**
 * Utilitário para validação, formatação e geração de CPF/CNPJ sintéticos.
 *
 * <p>Os documentos gerados aqui são apenas massa de demonstração: seguem o algoritmo
 * oficial de dígitos verificadores, mas não representam cadastros reais.</p>
 */
public final class CpfCnpjUtils {

    private static final int[] PESOS_CPF_PRIMEIRO = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CPF_SEGUNDO = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_PRIMEIRO = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_SEGUNDO = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CpfCnpjUtils() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Remove tudo que não for dígito.
     *
     * @param valor texto de entrada, possivelmente mascarado
     * @return somente os dígitos; string vazia quando a entrada é nula
     */
    public static String somenteDigitos(String valor) {
        // Entrada nula vira string vazia para simplificar as validações.
        if (valor == null) {
            return "";
        }

        StringBuilder digitos = new StringBuilder(valor.length());

        // Percorre caractere por caractere, mantendo apenas 0-9.
        for (int i = 0; i < valor.length(); i++) {
            char caractere = valor.charAt(i);
            if (caractere >= '0' && caractere <= '9') {
                digitos.append(caractere);
            }
        }

        return digitos.toString();
    }

    /**
     * Valida um CPF pelo algoritmo dos dígitos verificadores.
     *
     * @param valor CPF com ou sem máscara
     * @return {@code true} quando o CPF tem 11 dígitos e os verificadores conferem
     */
    public static boolean isCpfValido(String valor) {
        // Normaliza a entrada para comparar apenas dígitos.
        String cpf = somenteDigitos(valor);

        // Um CPF válido tem exatamente 11 dígitos.
        if (cpf.length() != 11) {
            return false;
        }

        // Sequências repetidas são inválidas, mesmo que passem no cálculo.
        if (todosDigitosIguais(cpf)) {
            return false;
        }

        // Calcula o primeiro dígito verificador sobre os 9 primeiros dígitos.
        int primeiro = calcularDigito(cpf.substring(0, 9), PESOS_CPF_PRIMEIRO);

        // Calcula o segundo dígito verificador sobre os 10 primeiros dígitos.
        int segundo = calcularDigito(cpf.substring(0, 10), PESOS_CPF_SEGUNDO);

        // Compara os dois verificadores calculados com os informados.
        return cpf.charAt(9) - '0' == primeiro && cpf.charAt(10) - '0' == segundo;
    }

    /**
     * Valida um CNPJ pelo algoritmo dos dígitos verificadores.
     *
     * @param valor CNPJ com ou sem máscara
     * @return {@code true} quando o CNPJ tem 14 dígitos e os verificadores conferem
     */
    public static boolean isCnpjValido(String valor) {
        // Normaliza a entrada para comparar apenas dígitos.
        String cnpj = somenteDigitos(valor);

        // Um CNPJ válido tem exatamente 14 dígitos.
        if (cnpj.length() != 14) {
            return false;
        }

        // Sequências repetidas são inválidas, mesmo que passem no cálculo.
        if (todosDigitosIguais(cnpj)) {
            return false;
        }

        // Calcula o primeiro dígito verificador sobre os 12 primeiros dígitos.
        int primeiro = calcularDigito(cnpj.substring(0, 12), PESOS_CNPJ_PRIMEIRO);

        // Calcula o segundo dígito verificador sobre os 13 primeiros dígitos.
        int segundo = calcularDigito(cnpj.substring(0, 13), PESOS_CNPJ_SEGUNDO);

        // Compara os dois verificadores calculados com os informados.
        return cnpj.charAt(12) - '0' == primeiro && cnpj.charAt(13) - '0' == segundo;
    }

    /**
     * Valida CPF ou CNPJ conforme o tamanho do documento.
     *
     * @param valor documento com ou sem máscara
     * @return {@code true} quando é um CPF ou CNPJ válido
     */
    public static boolean isValido(String valor) {
        // Normaliza uma única vez para decidir qual algoritmo usar.
        String documento = somenteDigitos(valor);

        // 11 dígitos indicam CPF; 14 indicam CNPJ; qualquer outro tamanho é inválido.
        if (documento.length() == 11) {
            return isCpfValido(documento);
        }
        if (documento.length() == 14) {
            return isCnpjValido(documento);
        }
        return false;
    }

    /**
     * Formata um CPF ou CNPJ para exibição.
     *
     * @param valor documento com ou sem máscara
     * @return documento mascarado ou os próprios dígitos quando o tamanho é desconhecido
     */
    public static String formatar(String valor) {
        // Normaliza a entrada para evitar máscara duplicada.
        String documento = somenteDigitos(valor);

        // CPF: 000.000.000-00.
        if (documento.length() == 11) {
            return documento.substring(0, 3) + "." + documento.substring(3, 6) + "."
                    + documento.substring(6, 9) + "-" + documento.substring(9, 11);
        }

        // CNPJ: 00.000.000/0000-00.
        if (documento.length() == 14) {
            return documento.substring(0, 2) + "." + documento.substring(2, 5) + "."
                    + documento.substring(5, 8) + "/" + documento.substring(8, 12) + "-"
                    + documento.substring(12, 14);
        }

        // Tamanho desconhecido: devolve os dígitos para não esconder o problema.
        return documento;
    }

    /**
     * Gera um CPF sintético e válido a partir de um número sequencial.
     *
     * @param sequencial base determinística do documento
     * @return CPF com 11 dígitos, sem máscara
     */
    public static String gerarCpf(int sequencial) {
        // Usa 9 dígitos derivados do sequencial para a base do CPF.
        int base = Math.abs(sequencial) % 1_000_000_000;
        if (base == 0) {
            base = 1;
        }
        String noveDigitos = String.format("%09d", base);

        // Calcula o primeiro dígito verificador.
        int primeiro = calcularDigito(noveDigitos, PESOS_CPF_PRIMEIRO);

        // Calcula o segundo dígito verificador incluindo o primeiro.
        String dezDigitos = noveDigitos + primeiro;
        int segundo = calcularDigito(dezDigitos, PESOS_CPF_SEGUNDO);

        // Monta o CPF completo.
        return dezDigitos + segundo;
    }

    /**
     * Gera um CNPJ sintético e válido a partir de um número sequencial.
     *
     * @param sequencial base determinística do documento
     * @return CNPJ com 14 dígitos, sem máscara
     */
    public static String gerarCnpj(int sequencial) {
        // Usa 8 dígitos de raiz e a filial 0001 para formar os 12 primeiros dígitos.
        int base = Math.abs(sequencial) % 100_000_000;
        if (base == 0) {
            base = 1;
        }
        String dozeDigitos = String.format("%08d0001", base);

        // Calcula o primeiro dígito verificador.
        int primeiro = calcularDigito(dozeDigitos, PESOS_CNPJ_PRIMEIRO);

        // Calcula o segundo dígito verificador incluindo o primeiro.
        String trezeDigitos = dozeDigitos + primeiro;
        int segundo = calcularDigito(trezeDigitos, PESOS_CNPJ_SEGUNDO);

        // Monta o CNPJ completo.
        return trezeDigitos + segundo;
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;

        // Multiplica cada dígito pelo peso correspondente e soma.
        for (int i = 0; i < pesos.length; i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }

        // Regra oficial: resto < 2 gera 0; caso contrário, 11 - resto.
        int resto = soma % 11;
        if (resto < 2) {
            return 0;
        }
        return 11 - resto;
    }

    private static boolean todosDigitosIguais(String valor) {
        char primeiro = valor.charAt(0);

        // Compara cada posição com o primeiro caractere.
        for (int i = 1; i < valor.length(); i++) {
            if (valor.charAt(i) != primeiro) {
                return false;
            }
        }

        return true;
    }
}
