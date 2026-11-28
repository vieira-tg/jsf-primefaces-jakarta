package br.com.exemplo.crud.dto;

import br.com.exemplo.crud.entity.PedidoStatus;
import br.com.exemplo.crud.util.Formatos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Projeção de leitura de pedido para a tabela lazy.
 *
 * <p>O nome do cliente vem de um {@code JOIN} na consulta, evitando uma consulta
 * adicional por linha (N+1).</p>
 */
public class PedidoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String numero;
    private final String clienteNome;
    private final LocalDate dataPedido;
    private final BigDecimal valorTotal;
    private final PedidoStatus status;

    /**
     * Construtor usado pela expressão de construtor da Criteria API.
     */
    public PedidoDTO(Long id, String numero, String clienteNome, LocalDate dataPedido,
                     BigDecimal valorTotal, PedidoStatus status) {
        this.id = id;
        this.numero = numero;
        this.clienteNome = clienteNome;
        this.dataPedido = dataPedido;
        this.valorTotal = valorTotal;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public LocalDate getDataPedido() {
        return dataPedido;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public PedidoStatus getStatus() {
        return status;
    }

    public String getDataPedidoFormatada() {
        return Formatos.data(dataPedido);
    }

    public String getValorTotalFormatado() {
        return Formatos.moeda(valorTotal);
    }

    public String getStatusChave() {
        // A chave é resolvida no bundle de mensagens pela view.
        if (status == null) {
            return "";
        }
        return status.getChaveMensagem();
    }

    public String getStatusCss() {
        // Classe CSS auxiliar para colorir o status na tabela.
        if (status == null) {
            return "";
        }
        return status.name().toLowerCase(java.util.Locale.ROOT);
    }
}
