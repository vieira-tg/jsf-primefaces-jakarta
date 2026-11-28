package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.query.FiltroCliente;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.MatchMode;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("Mapeamento de filtros do PrimeFaces")
class FiltrosClienteTest {

    @Test
    @DisplayName("traduz campos, expressões EL e tipos de valor")
    void deveTraduzirFiltros() {
        Map<String, FilterMeta> filtros = new HashMap<>();
        filtros.put("nome", FilterMeta.builder()
                .field("#{cliente.nome}")
                .filterValue("  Alfa  ")
                .matchMode(MatchMode.CONTAINS)
                .build());
        filtros.put("documento", FilterMeta.builder()
                .field("cliente.documento")
                .filterValue("123.456.789-09")
                .build());
        filtros.put("tipoPessoa", FilterMeta.builder()
                .field("tipoPessoa")
                .filterValue("fisica")
                .build());
        filtros.put("ativo", FilterMeta.builder()
                .field("ativo")
                .filterValue(Boolean.TRUE)
                .build());
        filtros.put("desconhecido", FilterMeta.builder()
                .field("campoInexistente")
                .filterValue("x")
                .build());

        FiltroCliente filtro = FiltrosCliente.de(filtros);

        assertEquals("Alfa", filtro.nome());
        assertEquals("123.456.789-09", filtro.documento());
        assertEquals(TipoPessoa.FISICA, filtro.tipoPessoa());
        assertEquals(Boolean.TRUE, filtro.ativo());
        assertNull(filtro.cidade());
        assertNull(filtro.email());
    }

    @Test
    @DisplayName("ignora filtros vazios e enums inválidos")
    void deveIgnorarValoresInvalidos() {
        Map<String, FilterMeta> filtros = new HashMap<>();
        filtros.put("nome", FilterMeta.builder().field("nome").filterValue("   ").build());
        filtros.put("tipoPessoa", FilterMeta.builder().field("tipoPessoa").filterValue("OUTRO").build());

        FiltroCliente filtro = FiltrosCliente.de(filtros);

        assertNull(filtro.nome());
        assertNull(filtro.tipoPessoa());
    }

    @Test
    @DisplayName("mapa nulo vira filtro vazio")
    void deveAceitarMapaNulo() {
        FiltroCliente filtro = FiltrosCliente.de(null);

        assertNull(filtro.nome());
        assertNull(filtro.ativo());
    }
}
