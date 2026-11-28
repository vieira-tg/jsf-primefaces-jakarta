package br.com.exemplo.crud.web.exception;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.application.ViewExpiredException;
import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ExceptionQueuedEvent;

import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tratamento global de exceções do Jakarta Faces.
 *
 * <p>{@link ViewExpiredException} é convertida em mensagem flash + redirecionamento
 * para uma página amigável. As demais exceções são logadas e seguem para o handler
 * padrão, que encaminha para a página de erro configurada no {@code web.xml}.</p>
 */
public class AppExceptionHandler extends ExceptionHandlerWrapper {

    private static final Logger LOG = Logger.getLogger(AppExceptionHandler.class.getName());

    public AppExceptionHandler(ExceptionHandler wrapped) {
        super(wrapped);
    }

    @Override
    public void handle() {
        Iterator<ExceptionQueuedEvent> eventos = getUnhandledExceptionQueuedEvents().iterator();

        while (eventos.hasNext()) {
            ExceptionQueuedEvent evento = eventos.next();
            Throwable causa = evento.getContext().getException();

            if (causa instanceof ViewExpiredException) {
                // A view expirou: remove o evento e redireciona com mensagem flash.
                eventos.remove();
                redirecionarSessaoExpirada();
                continue;
            }

            // Exceções inesperadas ficam registradas para diagnóstico no servidor.
            LOG.log(Level.SEVERE, "Erro não tratado durante o ciclo de vida do Faces.", causa);
        }

        // Deixa o handler padrão processar o que restou (incluindo a página de erro).
        getWrapped().handle();
    }

    private void redirecionarSessaoExpirada() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (contexto == null) {
            return;
        }

        try {
            // Mantém a mensagem durante o redirect.
            contexto.getExternalContext().getFlash().setKeepMessages(true);

            String mensagem = contexto.getApplication()
                    .getResourceBundle(contexto, "msg")
                    .getString("erro.sessao.expirada");
            contexto.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, mensagem, null));

            // Navegação explícita para a página de sessão expirada.
            contexto.getApplication().getNavigationHandler()
                    .handleNavigation(contexto, null, "/erro/expirada.xhtml?faces-redirect=true");
        } catch (RuntimeException e) {
            // Se a navegação falhar, a página de erro padrão assume.
            LOG.log(Level.SEVERE, "Falha ao redirecionar ViewExpiredException.", e);
        }
    }
}
