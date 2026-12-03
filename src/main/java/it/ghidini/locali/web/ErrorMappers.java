package it.ghidini.locali.web;

import io.quarkus.security.ForbiddenException;
import it.ghidini.locali.exception.AccessDeniedException;
import it.ghidini.locali.exception.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.Map;

/** Trasforma le eccezioni in una pagina d'errore, oppure in JSON per le chiamate a /api. */
public class ErrorMappers {

    @ServerExceptionMapper
    public Response notFound(NotFoundException e, UriInfo uri) {
        return error(404, "Non trovato", e.getMessage(), uri);
    }

    @ServerExceptionMapper
    public Response accessDenied(AccessDeniedException e, UriInfo uri) {
        return error(403, "Accesso negato", e.getMessage(), uri);
    }

    /** Lanciata da Quarkus quando un utente loggato non ha il ruolo richiesto da @RolesAllowed. */
    @ServerExceptionMapper
    public Response forbidden(ForbiddenException e, UriInfo uri) {
        return error(403, "Accesso negato", "Questa operazione è riservata ai moderatori.", uri);
    }

    private static Response error(int status, String title, String message, UriInfo uri) {
        if (uri.getPath().startsWith("/api")) {
            return Response.status(status)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("status", status, "error", message))
                    .build();
        }
        return Response.status(status)
                .type(MediaType.TEXT_HTML)
                .entity(Templates.error(status, title, message))
                .build();
    }
}
