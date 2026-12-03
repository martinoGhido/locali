package it.ghidini.locali.web;

import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.Authenticated;
import it.ghidini.locali.entity.Role;
import it.ghidini.locali.entity.Venue;
import it.ghidini.locali.exception.AccessDeniedException;
import it.ghidini.locali.exception.InvalidInputException;
import it.ghidini.locali.security.CurrentUser;
import it.ghidini.locali.service.ReviewService;
import it.ghidini.locali.service.VenueForm;
import it.ghidini.locali.service.VenueService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.RestPath;

import java.net.URI;

/**
 * Pagine dei locali. Vedere un locale è pubblico; aggiungere, modificare e recensire
 * richiede il login; eliminare recensioni è riservato ai moderatori.
 */
@Path("/venues")
@Produces(MediaType.TEXT_HTML)
public class VenueResource {

    private final VenueService venues;
    private final ReviewService reviews;
    private final CurrentUser currentUser;

    public VenueResource(VenueService venues, ReviewService reviews, CurrentUser currentUser) {
        this.venues = venues;
        this.reviews = reviews;
        this.currentUser = currentUser;
    }

    @GET
    @Path("{id}")
    public TemplateInstance detail(@RestPath Long id) {
        return detailPage(id, null);
    }

    @GET
    @Path("new")
    @Authenticated
    public TemplateInstance newForm() {
        return Templates.venueForm(new VenueForm(), null, null);
    }

    @POST
    @Path("new")
    @Authenticated
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response create(@BeanParam VenueForm form) {
        try {
            Venue venue = venues.create(form, currentUser.get());
            return redirectTo(venue.id);
        } catch (InvalidInputException e) {
            return badRequest(Templates.venueForm(form, null, e.getMessage()));
        }
    }

    @GET
    @Path("{id}/edit")
    @Authenticated
    public TemplateInstance editForm(@RestPath Long id) {
        Venue venue = venues.get(id);
        if (!venues.canEdit(venue, currentUser.get())) {
            throw new AccessDeniedException("Puoi modificare solo i locali che hai aggiunto tu.");
        }
        VenueForm form = new VenueForm();
        form.name = venue.name;
        form.address = venue.address;
        form.city = venue.city;
        form.photos = String.join("\n", venue.photos);
        form.categories = String.join(", ", venue.categories);
        return Templates.venueForm(form, id, null);
    }

    @POST
    @Path("{id}/edit")
    @Authenticated
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response update(@RestPath Long id, @BeanParam VenueForm form) {
        try {
            venues.update(id, form, currentUser.get());
            return redirectTo(id);
        } catch (InvalidInputException e) {
            return badRequest(Templates.venueForm(form, id, e.getMessage()));
        }
    }

    @POST
    @Path("{id}/reviews")
    @Authenticated
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response addReview(@RestPath Long id, @RestForm Integer rating, @RestForm String text) {
        try {
            reviews.add(id, rating, text, currentUser.get());
            return redirectTo(id);
        } catch (InvalidInputException e) {
            return badRequest(detailPage(id, e.getMessage()));
        }
    }

    @POST
    @Path("{id}/reviews/{reviewId}/delete")
    @RolesAllowed(Role.MODERATOR)
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response deleteReview(@RestPath Long id, @RestPath Long reviewId) {
        reviews.delete(id, reviewId);
        return redirectTo(id);
    }

    private TemplateInstance detailPage(Long id, String error) {
        Venue venue = venues.get(id);
        return Templates.venueDetail(venue, reviews.summaryOf(id), reviews.findByVenue(id),
                venues.canEdit(venue, currentUser.get()), error);
    }

    private static Response redirectTo(Long venueId) {
        return Response.seeOther(URI.create("/venues/" + venueId)).build();
    }

    private static Response badRequest(TemplateInstance page) {
        return Response.status(Response.Status.BAD_REQUEST).entity(page).build();
    }
}
