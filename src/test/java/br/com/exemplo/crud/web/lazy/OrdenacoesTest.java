package br.com.exemplo.crud.web.lazy;

import br.com.exemplo.crud.query.Ordenacao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Mapeamento de ordenação do PrimeFaces")
class OrdenacoesTest {

    @Test
    @DisplayName("respeita prioridade e direção da multi-ordenação")
    void deveTraduzirOrdenacaoMultipla() {
        Map<String, SortMeta> sortBy = new HashMap<>();
        sortBy.put("cidade", SortMeta.builder()
                .field("#{cliente.cidade}")
                .order(SortOrder.ASCENDING)
                .priority(1)
                .build());
        sortBy.put("nome", SortMeta.builder()
                .field("cliente.nome")
                .order(SortOrder.DESCENDING)
                .priority(0)
                .build());
        sortBy.put("email", SortMeta.builder()
                .field("email")
                .order(SortOrder.UNSORTED)
                .priority(2)
                .build());

        List<Ordenacao> ordenacoes = Ordenacoes.de(sortBy);

        assertEquals(2, ordenacoes.size());
        assertEquals(new Ordenacao("nome", false), ordenacoes.get(0));
        assertEquals(new Ordenacao("cidade", true), ordenacoes.get(1));
    }

    @Test
    @DisplayName("mapa nulo ou vazio resulta em lista vazia")
    void deveAceitarMapaVazio() {
        assertTrue(Ordenacoes.de(null).isEmpty());
        assertTrue(Ordenacoes.de(Map.of()).isEmpty());
    }
}
