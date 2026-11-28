package br.com.exemplo.crud.query;

import br.com.exemplo.crud.entity.Cliente;
import br.com.exemplo.crud.entity.TipoPessoa;
import br.com.exemplo.crud.util.CpfCnpjUtils;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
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
 * Montagem testável da consulta de clientes com Criteria API.
 *
 * <p>Esta classe não conhece o bean, o PrimeFaces nem o {@code EntityManager}. Ela
 * recebe um {@link CriteriaBuilder} e um {@link Root} e devolve predicados/ordenações.
 * Assim, filtro, ordenação e paginação podem ser testados fora da camada web.</p>
 */
public final class ClienteConsulta {

    /** Limite de segurança para o tamanho da página. */
    public static final int TAMANHO_MAXIMO_PAGINA = 100;

    private static final char ESCAPE_LIKE = '\\';

    private ClienteConsulta() {
        // Classe utilitária de consulta.
    }

    /**
     * Monta os predicados da listagem e do count.
     *
     * @param cb     builder da consulta
     * @param root   raiz de {@link Cliente}
     * @param filtro filtros normalizados
     * @return lista de predicados (nunca nula)
     */
    public static List<Predicate> predicados(CriteriaBuilder cb, Root<Cliente> root, FiltroCliente filtro) {
        List<Predicate> predicados = new ArrayList<>();

        // Sem filtro: o count e a listagem não recebem restrição.
        if (filtro == null) {
            return predicados;
        }

        // Nome: busca parcial, sem diferenciar maiúsculas/minúsculas.
        if (temTexto(filtro.nome())) {
            Path<String> nome = root.get("nome");
            String padrao = "%" + escaparLike(normalizarTexto(filtro.nome())) + "%";

            // lower(nome) LIKE %valor% com escape de curingas do usuário.
            predicados.add(cb.like(cb.lower(nome), padrao, ESCAPE_LIKE));
        }

        // Documento: compara somente dígitos, aceitando entrada mascarada.
        if (temTexto(filtro.documento())) {
            Path<String> documento = root.get("documento").get("valor");
            String digitos = CpfCnpjUtils.somenteDigitos(filtro.documento());

            // Só cria o predicado se restarem dígitos após a normalização.
            if (!digitos.isEmpty()) {
                predicados.add(cb.like(documento, "%" + digitos + "%", ESCAPE_LIKE));
            }
        }

        // Cidade: busca parcial, sem diferenciar maiúsculas/minúsculas.
        if (temTexto(filtro.cidade())) {
            Path<String> cidade = root.get("cidade");
            String padrao = "%" + escaparLike(normalizarTexto(filtro.cidade())) + "%";

            // lower(cidade) LIKE %valor%.
            predicados.add(cb.like(cb.lower(cidade), padrao, ESCAPE_LIKE));
        }

        // UF: igualdade exata em maiúsculas.
        if (temTexto(filtro.uf())) {
            Path<String> uf = root.get("uf");

            // A UF é armazenada com duas letras maiúsculas.
            predicados.add(cb.equal(uf, normalizarUf(filtro.uf())));
        }

        // E-mail: busca parcial, sem diferenciar maiúsculas/minúsculas.
        if (temTexto(filtro.email())) {
            Path<String> email = root.get("email");
            String padrao = "%" + escaparLike(normalizarTexto(filtro.email())) + "%";

            // lower(email) LIKE %valor%.
            predicados.add(cb.like(cb.lower(email), padrao, ESCAPE_LIKE));
        }

        // Tipo de pessoa: igualdade pelo enum.
        if (filtro.tipoPessoa() != null) {
            Path<TipoPessoa> tipoPessoa = root.get("tipoPessoa");

            // Filtro de seleção (FISICA/JURIDICA).
            predicados.add(cb.equal(tipoPessoa, filtro.tipoPessoa()));
        }

        // Ativo: igualdade booleana.
        if (filtro.ativo() != null) {
            Path<Boolean> ativo = root.get("ativo");

            // Filtro de seleção (sim/não).
            predicados.add(cb.equal(ativo, filtro.ativo()));
        }

        return predicados;
    }

    /**
     * Aplica a ordenação multi-coluna com allowlist e desempate por id.
     *
     * @param cb          builder da consulta
     * @param query       consulta que receberá o ORDER BY
     * @param root        raiz de {@link Cliente}
     * @param ordenacoes  ordenações solicitadas pelo dataTable
     */
    public static void aplicarOrdenacao(CriteriaBuilder cb, CriteriaQuery<?> query,
                                        Root<Cliente> root, List<Ordenacao> ordenacoes) {
        List<Order> ordens = new ArrayList<>();
        Set<String> camposUsados = new HashSet<>();

        // Percorre as ordenações na ordem em que o usuário clicou nos cabeçalhos.
        if (ordenacoes != null) {
            for (Ordenacao ordenacao : ordenacoes) {
                // Ignora campos fora da allowlist; isso também bloqueia injeção.
                Path<?> caminho = caminho(root, ordenacao.campo());
                if (caminho == null) {
                    continue;
                }

                // Evita ORDER BY duplicado para o mesmo campo.
                if (!camposUsados.add(ordenacao.campo())) {
                    continue;
                }

                // Monta ASC/DESC; o posicionamento de nulos segue o banco.
                ordens.add(ordenacao.ascendente() ? cb.asc(caminho) : cb.desc(caminho));
            }
        }

        // Desempate determinístico: sem ele, páginas podem variar entre requisições.
        if (!camposUsados.contains("id")) {
            ordens.add(cb.asc(root.get("id")));
        }

        // Um ORDER BY vazio não é necessário, mas o id garante resultado estável.
        query.orderBy(ordens);
    }

    /**
     * Allowlist de caminhos ordenáveis da entidade.
     *
     * @param root  raiz da consulta
     * @param campo nome lógico recebido do dataTable
     * @return caminho correspondente ou {@code null} quando não permitido
     */
    public static Path<?> caminho(Root<Cliente> root, String campo) {
        // Normaliza o nome para aceitar "nome" ou "cliente.nome".
        String nomeCampo = campo == null ? "" : campo;

        // Switch restrito: nenhum caminho é montado a partir de texto livre.
        return switch (nomeCampo) {
            case "nome" -> root.get("nome");
            case "documento" -> root.get("documento").get("valor");
            case "tipoPessoa" -> root.get("tipoPessoa");
            case "email" -> root.get("email");
            case "cidade" -> root.get("cidade");
            case "uf" -> root.get("uf");
            case "dataCadastro" -> root.get("dataCadastro");
            case "ativo" -> root.get("ativo");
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

    private static String normalizarUf(String valor) {
        return valor.trim().toUpperCase(Locale.ROOT);
    }

    private static String escaparLike(String valor) {
        // Escapa o próprio escape e os curingas do SQL LIKE.
        return valor.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
