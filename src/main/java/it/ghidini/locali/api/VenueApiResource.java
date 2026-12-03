package it.ghidini.locali.api;

import it.ghidini.locali.repository.RatingSummary;
import it.ghidini.locali.service.ReviewService;
import it.ghidini.locali.service.VenueService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestPath;
import org.jboss.resteasy.reactive.RestQuery;

import java.util.List;
import java.util.Map;

/** API JSON in sola lettura, pubblica. */
@Path("/api/venues")
@Produces(MediaType.APPLICATION_JSON)
public class VenueApiResource {

    private final VenueService venues;
    private final ReviewService reviews;
    private final VenueMapper mapper;

    public VenueApiResource(VenueService venues, ReviewService reviews, VenueMapper mapper) {
        this.venues = venues;
        this.reviews = reviews;
        this.mapper = mapper;
    }

    /** Tutti i locali, oppure quelli della città indicata: GET /api/venues?city=milano */
    @GET
    public List<VenueSummaryDto> list(@RestQuery String city) {
        Map<Long, RatingSummary> ratings = reviews.summaryByVenue();
        return venues.search(city).stream()
                .map(v -> mapper.toSummary(v, ratings.getOrDefault(v.id, RatingSummary.NONE)))
                .toList();
    }

    @GET
    @Path("{id}")
    public VenueDetailDto get(@RestPath Long id) {
        var venue = venues.get(id);
        return mapper.toDetail(venue, reviews.summaryOf(id), reviews.findByVenue(id));
    }
}
