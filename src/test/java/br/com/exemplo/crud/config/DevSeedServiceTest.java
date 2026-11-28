package br.com.exemplo.crud.config;

import br.com.exemplo.crud.support.PostgresTestSupport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Seed de desenvolvimento")
class DevSeedServiceTest extends PostgresTestSupport {

    @Test
    @DisplayName("cria clientes e pedidos uma única vez")
    void deveCriarSeedIdempotente() {
        DevSeedService seed = new DevSeedService(em, 55);
        seed.seedIfEmpty();
        em.flush();

        // Confere a quantidade de clientes e a soma dos pedidos (i % 4).
        long clientes = em.createQuery("select count(c) from Cliente c", Long.class).getSingleResult();
        long pedidos = em.createQuery("select count(p) from Pedido p", Long.class).getSingleResult();

        long pedidosEsperados = 0;
        for (int i = 1; i <= 55; i++) {
            pedidosEsperados += i % 4;
        }

        assertEquals(55L, clientes);
        assertEquals(pedidosEsperados, pedidos);

        // Uma segunda execução não duplica a massa.
        seed.seedIfEmpty();
        long clientesDepois = em.createQuery("select count(c) from Cliente c", Long.class).getSingleResult();
        assertEquals(55L, clientesDepois);
    }
}
