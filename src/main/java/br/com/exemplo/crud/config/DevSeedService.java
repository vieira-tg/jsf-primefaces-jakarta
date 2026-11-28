package br.com.exemplo.crud.config;

import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.Documento;
import br.com.exemplo.crud.entity.Pedido;
import br.com.exemplo.crud.entity.PedidoStatus;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.logging.Logger;

/**
 * Seed de desenvolvimento com clientes e pedidos fictícios.
 *
 * <p>Executa somente quando {@code APP_SEED_ENABLED=true} e a tabela de clientes está
 * vazia. A carga é determinística e usa lotes para não manter 5.000 entidades no
 * contexto de persistência.</p>
 */
@ApplicationScoped
public class DevSeedService {

    private static final Logger LOG = Logger.getLogger(DevSeedService.class.getName());

    private static final String[] CIDADES = {
            "São Paulo", "Campinas", "Rio de Janeiro", "Belo Horizonte", "Curitiba",
            "Porto Alegre", "Salvador", "Recife", "Fortaleza", "Brasília"
    };

    private static final String[] UFS = {
            "SP", "SP", "RJ", "MG", "PR", "RS", "BA", "PE", "CE", "DF"
    };

    @PersistenceContext(unitName = "appPU")
    private EntityManager em;

    @Inject
    @ConfigProperty(name = "app.seed.clientes", defaultValue = "5000")
    private int quantidadeClientes;

    /**
     * Construtor exigido pelo CDI.
     */
    public DevSeedService() {
        // Dependências injetadas pelo container.
    }

    /**
     * Construtor usado nos testes.
     *
     * @param em                 EntityManager de teste
     * @param quantidadeClientes quantidade de clientes a gerar
     */
    public DevSeedService(EntityManager em, int quantidadeClientes) {
        this.em = em;
        this.quantidadeClientes = quantidadeClientes;
    }

    /**
     * Cria a massa de dados se ainda não existir.
     */
    @Transactional
    public void seedIfEmpty() {
        // Quantidade inválida desliga o seed.
        if (quantidadeClientes <= 0) {
            LOG.info("Seed desabilitado: quantidade de clientes <= 0.");
            return;
        }

        // Conta os clientes existentes antes de inserir qualquer coisa.
        long existentes = em.createQuery("select count(c) from Cliente c", Long.class).getSingleResult();
        if (existentes > 0) {
            LOG.info(() -> "Seed ignorado: já existem " + existentes + " clientes.");
            return;
        }

        LOG.info(() -> "Iniciando seed de " + quantidadeClientes + " clientes fictícios.");

        // Data de referência única para toda a carga.
        LocalDate hoje = LocalDate.now();

        // Contador global de pedidos para gerar números únicos.
        int numeroPedido = 1;

        for (int i = 1; i <= quantidadeClientes; i++) {
            // 1. Define o tipo: 70% pessoa física, 30% pessoa jurídica.
            TipoPessoa tipo = (i % 10) < 7 ? TipoPessoa.FISICA : TipoPessoa.JURIDICA;

            // 2. Gera um documento sintético válido; o sequencial garante unicidade.
            String documento = tipo == TipoPessoa.FISICA
                    ? CpfCnpjUtils.gerarCpf(i)
                    : CpfCnpjUtils.gerarCnpj(i);

            // 3. Cria a entidade e preenche os dados básicos.
            Cliente cliente = new Cliente();
            cliente.setNome(tipo == TipoPessoa.FISICA
                    ? String.format("Cliente Demonstração %04d", i)
                    : String.format("Empresa Demonstração %04d", i));
            cliente.setTipoPessoa(tipo);
            cliente.setDocumento(new Documento(documento));
            cliente.setEmail(String.format("contato%04d@exemplo.test", i));
            cliente.setTelefone(String.format("(11) 90000-%04d", i));

            // 4. Escolhe cidade/UF de forma circular.
            int indiceLocalidade = (i - 1) % CIDADES.length;
            cliente.setCidade(CIDADES[indiceLocalidade]);
            cliente.setUf(UFS[indiceLocalidade]);

            // 5. Datas determinísticas dentro dos últimos 900 dias.
            LocalDate dataCadastro = hoje.minusDays((i % 900) + 1L);
            cliente.setDataCadastro(dataCadastro);

            // 6. A cada sete clientes, um fica inativo para exercitar o filtro.
            cliente.setAtivo(i % 7 != 0);

            // 7. Persiste o cliente.
            em.persist(cliente);

            // 8. Gera de 0 a 3 pedidos para o cliente.
            int quantidadePedidos = i % 4;
            for (int j = 0; j < quantidadePedidos; j++) {
                // 8.1. Cria o pedido e o vincula ao cliente ainda gerenciado.
                Pedido pedido = new Pedido();
                pedido.setNumero(String.format("PED-%06d", numeroPedido));
                pedido.setCliente(cliente);

                // 8.2. Data posterior ao cadastro, mas dentro do período da demo.
                pedido.setDataPedido(dataCadastro.plusDays(15L + (j * 30L) + (i % 20)));

                // 8.3. Valor sintético entre R$ 50,00 e aproximadamente R$ 5.000,00.
                long centavos = 5_000L + ((long) i * 37L + (long) j * 19L) % 495_000L;
                pedido.setValorTotal(BigDecimal.valueOf(centavos, 2));

                // 8.4. Status circular entre os valores do enum.
                PedidoStatus[] status = PedidoStatus.values();
                pedido.setStatus(status[(i + j) % status.length]);

                // 8.5. Persiste o pedido.
                em.persist(pedido);

                // 8.6. Incrementa o contador para o próximo número único.
                numeroPedido++;
            }

            // 9. A cada 200 clientes, descarrega e limpa o contexto para controlar memória.
            if (i % 200 == 0) {
                em.flush();
                em.clear();
                LOG.info("Seed: " + i + " clientes processados.");
            }
        }

        // 10. Garante que os últimos registros sejam enviados ao banco.
        em.flush();
        em.clear();

        LOG.info("Seed concluído: " + quantidadeClientes + " clientes e "
                + (numeroPedido - 1) + " pedidos.");
    }
}
