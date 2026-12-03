package it.ghidini.locali.web;

import io.quarkus.qute.TemplateInstance;
import it.ghidini.locali.entity.Role;
import it.ghidini.locali.service.UserService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestQuery;

import java.net.URI;

/** Pannello dei moderatori: elenco utenti e promozione a moderatore. */
@Path("/moderator")
@RolesAllowed(Role.MODERATOR)
@Produces(MediaType.TEXT_HTML)
public class ModeratorResource {

    private final UserService users;

    public ModeratorResource(UserService users) {
        this.users = users;
    }

    @GET
    public TemplateInstance panel(@RestQuery boolean promoted) {
        return Templates.moderator(users.listAll(), promoted);
    }

    @POST
    @Path("users/{id}/promote")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response promote(@RestPath Long id) {
        users.promoteToModerator(id);
        return Response.seeOther(URI.create("/moderator?promoted=true")).build();
    }
}
