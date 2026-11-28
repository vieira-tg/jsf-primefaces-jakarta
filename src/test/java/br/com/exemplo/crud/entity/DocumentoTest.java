package br.com.exemplo.crud.entity;

import br.com.exemplo.crud.util.CpfCnpjUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@DisplayName("Value object Documento")
class DocumentoTest {

    @Test
    @DisplayName("normaliza a máscara e formata para exibição")
    void deveNormalizarEFormatar() {
        // Gera um CPF válido e o cria a partir da versão mascarada.
        String cpf = CpfCnpjUtils.gerarCpf(77);
        Documento documento = new Documento(CpfCnpjUtils.formatar(cpf));

        // O valor interno não tem máscara; a saída é formatada.
        assertEquals(cpf, documento.getValor());
        assertEquals(CpfCnpjUtils.formatar(cpf), documento.getFormatado());
        assertEquals(documento.getFormatado(), documento.toString());
    }

    @Test
    @DisplayName("compara documentos pelo valor")
    void deveCompararPeloValor() {
        String cpf = CpfCnpjUtils.gerarCpf(88);

        // Duas instâncias com o mesmo valor são iguais e têm o mesmo hash.
        Documento primeiro = new Documento(cpf);
        Documento segundo = new Documento(CpfCnpjUtils.formatar(cpf));
        assertEquals(primeiro, segundo);
        assertEquals(primeiro.hashCode(), segundo.hashCode());

        // Documentos diferentes não são iguais.
        assertNotEquals(primeiro, new Documento(CpfCnpjUtils.gerarCpf(89)));
    }
}
