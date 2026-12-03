package it.ghidini.locali.web;

import io.quarkus.qute.TemplateInstance;
import it.ghidini.locali.exception.InvalidInputException;
import it.ghidini.locali.service.UserService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.RestQuery;

import java.net.URI;

/**
 * Registrazione, pagina di login e logout.
 * Il controllo della password lo fa Quarkus: il form di login invia a /j_security_check.
 */
@Path("/")
@Produces(MediaType.TEXT_HTML)
public class AuthResource {

    private final UserService users;
    private final String sessionCookie;

    public AuthResource(UserService users,
                        @ConfigProperty(name = "quarkus.http.auth.form.cookie-name") String sessionCookie) {
        this.users = users;
        this.sessionCookie = sessionCookie;
    }

    @GET
    @Path("login")
    public TemplateInstance login(@RestQuery boolean error, @RestQuery boolean registered) {
        return Templates.login(error, registered);
    }

    @GET
    @Path("register")
    public TemplateInstance registerForm() {
        return Templates.register("", null);
    }

    @POST
    @Path("register")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response register(@RestForm String username, @RestForm String password) {
        try {
            users.register(username, password);
            return Response.seeOther(URI.create("/login?registered=true")).build();
        } catch (InvalidInputException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Templates.register(username, e.getMessage()))
                    .build();
        }
    }

    /** In POST (con token CSRF), così un link esterno non può fare il logout al posto dell'utente. */
    @POST
    @Path("logout")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response logout() {
        NewCookie expired = new NewCookie.Builder(sessionCookie)
                .path("/")
                .maxAge(0)
                .httpOnly(true)
                .build();
        return Response.seeOther(URI.create("/")).cookie(expired).build();
    }
}
