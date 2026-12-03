package it.ghidini.locali.web;

import io.quarkus.qute.TemplateInstance;
import it.ghidini.locali.repository.RatingSummary;
import it.ghidini.locali.service.ReviewService;
import it.ghidini.locali.service.VenueService;
import it.ghidini.locali.web.Templates.VenueCard;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestQuery;

import java.util.Map;

/** Pagina principale: elenco dei locali con ricerca per città. Pubblica. */
@Path("/")
public class HomeResource {

    private final VenueService venues;
    private final ReviewService reviews;

    public HomeResource(VenueService venues, ReviewService reviews) {
        this.venues = venues;
        this.reviews = reviews;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance home(@RestQuery String city) {
        Map<Long, RatingSummary> ratings = reviews.summaryByVenue();
        var cards = venues.search(city).stream()
                .map(v -> new VenueCard(v, ratings.getOrDefault(v.id, RatingSummary.NONE)))
                .toList();
        return Templates.home(cards, city == null ? "" : city.trim());
    }
}
