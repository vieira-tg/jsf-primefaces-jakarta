package br.com.exemplo.crud.web.bean;

import br.com.exemplo.crud.entity.PedidoStatus;
import br.com.exemplo.crud.service.PedidoService;
import br.com.exemplo.crud.web.lazy.PedidoLazyDataModel;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * Bean da consulta de pedidos.
 */
@Named("pedidoBean")
@ViewScoped
public class PedidoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private PedidoService pedidoService;

    private PedidoLazyDataModel pedidos;
    private PedidoStatus filtroStatus;

    /**
     * Inicializa o lazy model da view.
     */
    @PostConstruct
    public void iniciar() {
        pedidos = new PedidoLazyDataModel(pedidoService);
    }

    public PedidoLazyDataModel getPedidos() {
        return pedidos;
    }

    public List<PedidoStatus> getStatus() {
        return List.of(PedidoStatus.values());
    }

    public PedidoStatus getFiltroStatus() {
        return filtroStatus;
    }

    public void setFiltroStatus(PedidoStatus filtroStatus) {
        this.filtroStatus = filtroStatus;
    }
}
