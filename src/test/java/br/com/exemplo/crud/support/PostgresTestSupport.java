package br.com.exemplo.crud.support;

import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.Documento;
import br.com.exemplo.crud.entity.Pedido;
import br.com.exemplo.crud.entity.PedidoStatus;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Infraestrutura compartilhada dos testes de integração com PostgreSQL real.
 *
 * <p>O container e o {@link EntityManagerFactory} são criados uma única vez por JVM.
 * Cada teste roda em uma transação com rollback no final, mantendo o banco limpo. O
 * Testcontainers/Ryuk remove o container ao encerrar o processo.</p>
 */
public abstract class PostgresTestSupport {

    private static PostgreSQLContainer<?> postgres;
    protected static EntityManagerFactory emf;
    private static RuntimeException falhaInfraestrutura;

    protected EntityManager em;

    @BeforeEach
    void abrirTransacao() {
        garantirInfraestrutura();
        em = emf.createEntityManager();
        em.getTransaction().begin();
    }

    @AfterEach
    void desfazerTransacao() {
        if (em != null) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    private static synchronized void garantirInfraestrutura() {
        // Já inicializado por outra classe de teste.
        if (emf != null) {
            return;
        }

        // Uma falha de inicialização não deve reiniciar o container a cada teste.
        if (falhaInfraestrutura != null) {
            throw falhaInfraestrutura;
        }

        // Sem Docker, a classe é marcada como ignorada em vez de falhar o build local.
        Assumptions.assumeTrue(DockerClientFactory.instance().isDockerAvailable(),
                "Docker não está disponível para os testes Testcontainers.");

        try {
            // PostgreSQL real, na mesma versão usada pelo Compose.
            postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:18.7-alpine"))
                    .withDatabaseName("crud_demo")
                    .withUsername("crud")
                    .withPassword("crud");
            postgres.start();

            // O schema é criado exatamente como em produção, pelo Flyway.
            Flyway.configure()
                    .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                    .locations("classpath:db/migration")
                    .load()
                    .migrate();

            // Hibernate valida o mapeamento contra o schema criado pelo Flyway.
            Map<String, Object> propriedades = new HashMap<>();
            propriedades.put("jakarta.persistence.jdbc.url", postgres.getJdbcUrl());
            propriedades.put("jakarta.persistence.jdbc.user", postgres.getUsername());
            propriedades.put("jakarta.persistence.jdbc.password", postgres.getPassword());
            propriedades.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
            propriedades.put("hibernate.hbm2ddl.auto", "validate");
            propriedades.put("hibernate.generate_statistics", "true");
            propriedades.put("hibernate.jdbc.time_zone", "UTC");

            emf = Persistence.createEntityManagerFactory("testPU", propriedades);
        } catch (RuntimeException e) {
            falhaInfraestrutura = e;
            throw e;
        }
    }

    /**
     * Cria um cliente de teste com documento sintético válido.
     */
    protected Cliente criarCliente(int sequencial, String nome, String cidade, String uf,
                                   TipoPessoa tipo, boolean ativo, LocalDate dataCadastro) {
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setTipoPessoa(tipo);
        cliente.setDocumento(new Documento(tipo == TipoPessoa.FISICA
                ? CpfCnpjUtils.gerarCpf(sequencial)
                : CpfCnpjUtils.gerarCnpj(sequencial)));
        cliente.setEmail("cliente" + sequencial + "@exemplo.test");
        cliente.setTelefone("(11) 90000-0000");
        cliente.setCidade(cidade);
        cliente.setUf(uf);
        cliente.setDataCadastro(dataCadastro);
        cliente.setAtivo(ativo);
        em.persist(cliente);
        return cliente;
    }

    /**
     * Cria um pedido de teste vinculado ao cliente.
     */
    protected Pedido criarPedido(Cliente cliente, String numero, LocalDate dataPedido,
                                 BigDecimal valorTotal, PedidoStatus status) {
        Pedido pedido = new Pedido();
        pedido.setNumero(numero);
        pedido.setCliente(cliente);
        pedido.setDataPedido(dataPedido);
        pedido.setValorTotal(valorTotal);
        pedido.setStatus(status);
        em.persist(pedido);
        return pedido;
    }

    /**
     * Envia as alterações ao banco e limpa o contexto para forçar consultas reais.
     */
    protected void flushELimpar() {
        em.flush();
        em.clear();
    }
}
