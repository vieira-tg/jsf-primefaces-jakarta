package br.com.exemplo.crud.query;

import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.Pedido;
import br.com.exemplo.crud.entity.PedidoStatus;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Montagem testável da consulta de pedidos.
 *
 * <p>O {@code JOIN} com cliente é explícito e acontece uma única vez por consulta. O
 * nome do cliente é projetado no DTO, portanto não há consulta adicional por linha.</p>
 */
public final class PedidoConsulta {

    private static final char ESCAPE_LIKE = '\\';

    private PedidoConsulta() {
        // Classe utilitária de consulta.
    }

    /**
     * Cria o join obrigatório com o cliente.
     *
     * @param root raiz de {@link Pedido}
     * @return join para cliente
     */
    public static Join<Pedido, Cliente> joinCliente(Root<Pedido> root) {
        // INNER JOIN é seguro porque cliente_id é NOT NULL.
        return root.join("cliente", JoinType.INNER);
    }

    /**
     * Monta os predicados da listagem e do count.
     *
     * @param cb      builder da consulta
     * @param root    raiz de {@link Pedido}
     * @param cliente join já criado com {@link #joinCliente(Root)}
     * @param filtro  filtros normalizados
     * @return lista de predicados (nunca nula)
     */
    public static List<Predicate> predicados(CriteriaBuilder cb, Root<Pedido> root,
                                             Join<Pedido, Cliente> cliente, FiltroPedido filtro) {
        List<Predicate> predicados = new ArrayList<>();

        // Sem filtro: nenhuma restrição é adicionada.
        if (filtro == null) {
            return predicados;
        }

        // Número do pedido: busca parcial, sem diferenciar maiúsculas/minúsculas.
        if (temTexto(filtro.numero())) {
            Path<String> numero = root.get("numero");
            String padrao = "%" + escaparLike(normalizarTexto(filtro.numero())) + "%";

            // lower(numero) LIKE %valor%.
            predicados.add(cb.like(cb.lower(numero), padrao, ESCAPE_LIKE));
        }

        // Nome do cliente: filtro sobre o join, não sobre uma coleção carregada.
        if (temTexto(filtro.clienteNome())) {
            Path<String> nome = cliente.get("nome");
            String padrao = "%" + escaparLike(normalizarTexto(filtro.clienteNome())) + "%";

            // lower(cliente.nome) LIKE %valor%.
            predicados.add(cb.like(cb.lower(nome), padrao, ESCAPE_LIKE));
        }

        // Status: igualdade pelo enum.
        if (filtro.status() != null) {
            Path<PedidoStatus> status = root.get("status");

            // Filtro de seleção do status.
            predicados.add(cb.equal(status, filtro.status()));
        }

        return predicados;
    }

    /**
     * Aplica a ordenação multi-coluna com allowlist e desempate por id.
     *
     * @param cb         builder da consulta
     * @param query      consulta que receberá o ORDER BY
     * @param root       raiz de {@link Pedido}
     * @param cliente    join com o cliente
     * @param ordenacoes ordenações solicitadas pelo dataTable
     */
    public static void aplicarOrdenacao(CriteriaBuilder cb, CriteriaQuery<?> query,
                                        Root<Pedido> root, Join<Pedido, Cliente> cliente,
                                        List<Ordenacao> ordenacoes) {
        List<Order> ordens = new ArrayList<>();
        Set<String> camposUsados = new HashSet<>();

        // Percorre as ordenações na ordem escolhida pelo usuário.
        if (ordenacoes != null) {
            for (Ordenacao ordenacao : ordenacoes) {
                // Ignora qualquer campo fora da allowlist.
                Path<?> caminho = caminho(root, cliente, ordenacao.campo());
                if (caminho == null) {
                    continue;
                }

                // Evita repetir o mesmo campo no ORDER BY.
                if (!camposUsados.add(ordenacao.campo())) {
                    continue;
                }

                // Monta ASC/DESC; o posicionamento de nulos segue o banco.
                ordens.add(ordenacao.ascendente() ? cb.asc(caminho) : cb.desc(caminho));
            }
        }

        // Desempate determinístico para a paginação.
        if (!camposUsados.contains("id")) {
            ordens.add(cb.asc(root.get("id")));
        }

        query.orderBy(ordens);
    }

    /**
     * Allowlist de caminhos ordenáveis da entidade.
     *
     * @param root    raiz da consulta
     * @param cliente join com o cliente
     * @param campo   nome lógico recebido do dataTable
     * @return caminho correspondente ou {@code null} quando não permitido
     */
    public static Path<?> caminho(Root<Pedido> root, Join<Pedido, Cliente> cliente, String campo) {
        // Aceita nomes como "numero" e "pedido.numero".
        String nomeCampo = campo == null ? "" : campo;

        // Switch restrito: nada de caminho montado a partir de texto livre.
        return switch (nomeCampo) {
            case "numero" -> root.get("numero");
            case "clienteNome" -> cliente.get("nome");
            case "dataPedido" -> root.get("dataPedido");
            case "valorTotal" -> root.get("valorTotal");
            case "status" -> root.get("status");
            case "id" -> root.get("id");
            default -> null;
        };
    }

    private static boolean temTexto(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }

    private static String normalizarTexto(String valor) {
        return valor.trim().toLowerCase(Locale.ROOT);
    }

    private static String escaparLike(String valor) {
        // Escapa o próprio escape e os curingas do SQL LIKE.
        return valor.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
