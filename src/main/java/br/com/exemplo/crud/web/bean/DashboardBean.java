package br.com.exemplo.crud.web.bean;

import br.com.exemplo.crud.service.ClienteService;
import br.com.exemplo.crud.service.PedidoService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Bean do dashboard com totais fictícios.
 */
@Named("dashboardBean")
@ViewScoped
public class DashboardBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ClienteService clienteService;

    @Inject
    private PedidoService pedidoService;

    private long totalClientes;
    private long totalPedidos;

    /**
     * Carrega os totais ao abrir a página.
     */
    @PostConstruct
    public void iniciar() {
        totalClientes = clienteService.contarTodos();
        totalPedidos = pedidoService.contarTodos();
    }

    public long getTotalClientes() {
        return totalClientes;
    }

    public long getTotalPedidos() {
        return totalPedidos;
    }

    public String getTotalClientesFormatado() {
        // Separador de milhar no padrão pt-BR para o card do dashboard.
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(totalClientes);
    }

    public String getTotalPedidosFormatado() {
        // Separador de milhar no padrão pt-BR para o card do dashboard.
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(totalPedidos);
    }
}
