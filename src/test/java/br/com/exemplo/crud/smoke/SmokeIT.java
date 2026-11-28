package br.com.exemplo.crud.smoke;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.utility.DockerImageName;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste de fumaça: sobe PostgreSQL + WildFly com o WAR real e faz GET nas páginas.
 */
@DisplayName("Fumaça: WildFly + WAR + PostgreSQL")
class SmokeIT {

    private static Network network;
    private static PostgreSQLContainer<?> postgres;
    private static GenericContainer<?> app;
    private static HttpClient http;

    @BeforeAll
    static void subirAplicacao() {
        // Sem Docker, o teste é ignorado em vez de quebrar o build local.
        Assumptions.assumeTrue(DockerClientFactory.instance().isDockerAvailable(),
                "Docker não está disponível para o teste de fumaça.");

        Path war = Path.of("target", "jsf-primefaces-jakarta.war");
        Assumptions.assumeTrue(war.toFile().isFile(), "WAR ainda não foi empacotado.");

        network = Network.newNetwork();

        postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:18.7-alpine"))
                .withDatabaseName("crud_demo")
                .withUsername("crud")
                .withPassword("crud")
                .withNetwork(network)
                .withNetworkAliases("postgres");
        postgres.start();

        // A imagem é montada a partir do WAR já empacotado, sem repetir o Maven.
        ImageFromDockerfile imagem = new ImageFromDockerfile("jsf-primefaces-jakarta-smoke:test", false)
                .withFileFromPath("Dockerfile", Path.of("src/test/docker/Dockerfile.smoke"))
                .withFileFromPath("postgresql-module.xml", Path.of("src/main/docker/postgresql-module.xml"))
                .withFileFromPath("entrypoint.sh", Path.of("src/main/docker/entrypoint.sh"))
                .withFileFromPath("app.war", war);

        app = new GenericContainer<>(imagem)
                .withNetwork(network)
                .withNetworkAliases("app")
                .withEnv("DB_HOST", "postgres")
                .withEnv("DB_PORT", "5432")
                .withEnv("DB_NAME", "crud_demo")
                .withEnv("DB_USER", "crud")
                .withEnv("DB_PASSWORD", "crud")
                .withEnv("APP_SEED_ENABLED", "true")
                .withEnv("APP_SEED_CLIENTES", "5000")
                .withEnv("JAVA_OPTS", "-Xms128m -Xmx512m")
                .withExposedPorts(8080)
                .withLogConsumer(frame -> System.out.print("[smoke-app] " + frame.getUtf8String()))
                .waitingFor(Wait.forHttp("/")
                        .forPort(8080)
                        .forStatusCode(200)
                        .withStartupTimeout(Duration.ofMinutes(5)));
        app.start();

        http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @AfterAll
    static void derrubarAplicacao() {
        if (app != null) {
            app.stop();
        }
        if (postgres != null) {
            postgres.stop();
        }
        if (network != null) {
            network.close();
        }
    }

    @Test
    @DisplayName("página inicial responde e mostra os totais do seed")
    void paginaInicialResponde() throws Exception {
        HttpResponse<String> resposta = get("/");

        assertEquals(200, resposta.statusCode());
        assertTrue(resposta.body().contains("Clientes cadastrados"));
        assertTrue(resposta.body().contains("5.000"));
    }

    @Test
    @DisplayName("listagem de clientes responde com dataTable lazy")
    void listagemDeClientesResponde() throws Exception {
        HttpResponse<String> resposta = get("/clientes.xhtml");

        assertEquals(200, resposta.statusCode());
        assertTrue(resposta.body().contains("tblClientes"));
        assertTrue(resposta.body().contains("Cliente Demonstração"));
        assertTrue(resposta.body().contains("5.000"));
    }

    @Test
    @DisplayName("listagem de pedidos responde com join projetado")
    void listagemDePedidosResponde() throws Exception {
        HttpResponse<String> resposta = get("/pedidos.xhtml");

        assertEquals(200, resposta.statusCode());
        assertTrue(resposta.body().contains("tblPedidos"));
        assertTrue(resposta.body().contains("PED-"));
        assertTrue(resposta.body().contains("7.500"));
    }

    private HttpResponse<String> get(String caminho) throws Exception {
        String url = "http://" + app.getHost() + ":" + app.getMappedPort(8080) + caminho;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
