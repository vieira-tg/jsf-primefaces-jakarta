package br.com.exemplo.crud.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;

import javax.sql.DataSource;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Executa o Flyway uma única vez na subida da aplicação.
 *
 * <p>É um EJB {@link Singleton} anotado com {@link Startup}: o container garante a
 * execução no bootstrap, antes de atender requisições. Depois da migração, o seed de
 * desenvolvimento pode ser disparado por configuração.</p>
 */
@Singleton
@Startup
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class DatabaseMigrator {

    private static final Logger LOG = Logger.getLogger(DatabaseMigrator.class.getName());

    @Resource(lookup = "java:jboss/datasources/CrudDemoDS")
    private DataSource dataSource;

    @Inject
    private DevSeedService seedService;

    @Inject
    @ConfigProperty(name = "app.seed.enabled", defaultValue = "false")
    private boolean seedEnabled;

    /**
     * Executa a migração e, opcionalmente, o seed.
     */
    @PostConstruct
    public void migrar() {
        // O datasource é configurado no container por variáveis de ambiente.
        if (dataSource == null) {
            throw new IllegalStateException("Datasource CrudDemoDS não configurado.");
        }

        try {
            // Flyway usa o datasource JTA apenas para obter conexões JDBC.
            Flyway flyway = Flyway.configure()
                    .dataSource(dataSource)
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(false)
                    .cleanDisabled(true)
                    .load();

            // Aplica todas as migrações pendentes na ordem versionada.
            MigrateResult resultado = flyway.migrate();
            LOG.info(() -> "Flyway concluído: " + resultado.migrationsExecuted
                    + " migração(ões) aplicada(s).");

            // O seed é opcional e depende do perfil de execução.
            if (seedEnabled) {
                seedService.seedIfEmpty();
            } else {
                LOG.info("Seed desabilitado (APP_SEED_ENABLED=false).");
            }
        } catch (RuntimeException e) {
            // Falha de migração impede a aplicação de subir com schema inconsistente.
            LOG.log(Level.SEVERE, "Falha na migração ou no seed do banco.", e);
            throw new IllegalStateException("Falha ao inicializar o banco de dados.", e);
        }
    }
}
