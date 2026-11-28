package br.com.exemplo.crud.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CPF/CNPJ sintéticos")
class CpfCnpjUtilsTest {

    @Test
    @DisplayName("gera CPFs válidos e formatáveis")
    void deveGerarCpfValido() {
        for (int i = 1; i <= 1000; i++) {
            // Gera um documento determinístico para cada sequencial.
            String cpf = CpfCnpjUtils.gerarCpf(i);

            // O tamanho deve ser 11 e o algoritmo deve aceitar o resultado.
            assertEquals(11, cpf.length());
            assertTrue(CpfCnpjUtils.isCpfValido(cpf), "CPF inválido: " + cpf);

            // A formatação deve ter 14 caracteres e continuar válida.
            String formatado = CpfCnpjUtils.formatar(cpf);
            assertEquals(14, formatado.length());
            assertTrue(CpfCnpjUtils.isCpfValido(formatado), "CPF formatado inválido: " + formatado);
        }
    }

    @Test
    @DisplayName("gera CNPJs válidos e formatáveis")
    void deveGerarCnpjValido() {
        for (int i = 1; i <= 1000; i++) {
            // Gera um documento determinístico para cada sequencial.
            String cnpj = CpfCnpjUtils.gerarCnpj(i);

            // O tamanho deve ser 14 e o algoritmo deve aceitar o resultado.
            assertEquals(14, cnpj.length());
            assertTrue(CpfCnpjUtils.isCnpjValido(cnpj), "CNPJ inválido: " + cnpj);

            // A formatação deve ter 18 caracteres e continuar válida.
            String formatado = CpfCnpjUtils.formatar(cnpj);
            assertEquals(18, formatado.length());
            assertTrue(CpfCnpjUtils.isCnpjValido(formatado), "CNPJ formatado inválido: " + formatado);
        }
    }

    @Test
    @DisplayName("rejeita documentos inválidos, vazios e sequências repetidas")
    void deveRejeitarDocumentosInvalidos() {
        assertFalse(CpfCnpjUtils.isValido(null));
        assertFalse(CpfCnpjUtils.isValido(""));
        assertFalse(CpfCnpjUtils.isValido("00000000000"));
        assertFalse(CpfCnpjUtils.isValido("11111111111111"));
        assertFalse(CpfCnpjUtils.isValido("12345678900"));
        assertFalse(CpfCnpjUtils.isValido("123"));
    }

    @Test
    @DisplayName("aceita documento com máscara e remove a máscara")
    void deveNormalizarMascara() {
        // Gera um CPF e o apresenta no formato tradicional.
        String cpf = CpfCnpjUtils.gerarCpf(123);
        String mascarado = CpfCnpjUtils.formatar(cpf);

        // A validação aceita a entrada mascarada e a normalização devolve os dígitos.
        assertTrue(CpfCnpjUtils.isValido(mascarado));
        assertEquals(cpf, CpfCnpjUtils.somenteDigitos(mascarado));
        assertEquals("", CpfCnpjUtils.somenteDigitos(null));
    }

    @Test
    @DisplayName("não esconde documentos de tamanho desconhecido")
    void deveDevolverDigitosParaTamanhoDesconhecido() {
        assertEquals("123", CpfCnpjUtils.formatar("12.3"));
        assertEquals("", CpfCnpjUtils.formatar(null));
    }
}
