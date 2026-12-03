package it.ghidini.locali.api;

import it.ghidini.locali.entity.Review;
import it.ghidini.locali.entity.Venue;
import it.ghidini.locali.repository.RatingSummary;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Converte le entity in DTO: l'API espone solo i campi pensati per l'esterno
 * (mai, ad esempio, l'hash della password del creatore).
 */
@ApplicationScoped
public class VenueMapper {

    public VenueSummaryDto toSummary(Venue venue, RatingSummary rating) {
        return new VenueSummaryDto(venue.id, venue.name, venue.address, venue.city,
                List.copyOf(venue.categories), average(rating), rating.count());
    }

    public VenueDetailDto toDetail(Venue venue, RatingSummary rating, List<Review> reviews) {
        return new VenueDetailDto(venue.id, venue.name, venue.address, venue.city,
                List.copyOf(venue.categories), List.copyOf(venue.photos), venue.creator.username,
                average(rating), rating.count(),
                reviews.stream().map(this::toDto).toList());
    }

    public ReviewDto toDto(Review review) {
        return new ReviewDto(review.id, review.author.username, review.rating, review.text, review.createdAt);
    }

    private static Double average(RatingSummary rating) {
        return rating.hasReviews() ? Math.round(rating.average() * 10) / 10.0 : null;
    }
}
