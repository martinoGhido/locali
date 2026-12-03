package it.ghidini.locali.service;

import it.ghidini.locali.entity.Review;
import it.ghidini.locali.entity.User;
import it.ghidini.locali.entity.Venue;
import it.ghidini.locali.exception.InvalidInputException;
import it.ghidini.locali.exception.NotFoundException;
import it.ghidini.locali.repository.RatingSummary;
import it.ghidini.locali.repository.ReviewRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ReviewService {

    private static final int MAX_TEXT = 2000;

    private final ReviewRepository reviews;
    private final VenueService venues;

    public ReviewService(ReviewRepository reviews, VenueService venues) {
        this.reviews = reviews;
        this.venues = venues;
    }

    public List<Review> findByVenue(Long venueId) {
        return reviews.findByVenue(venueId);
    }

    public RatingSummary summaryOf(Long venueId) {
        return reviews.summaryOf(venueId);
    }

    public Map<Long, RatingSummary> summaryByVenue() {
        return reviews.summaryByVenue();
    }

    @Transactional
    public Review add(Long venueId, Integer rating, String text, User author) {
        Venue venue = venues.get(venueId);
        if (rating == null || rating < 1 || rating > 5) {
            throw new InvalidInputException("Scegli un voto da 1 a 5.");
        }
        String body = text == null ? "" : text.trim();
        if (body.length() > MAX_TEXT) {
            throw new InvalidInputException("La recensione può avere al massimo " + MAX_TEXT + " caratteri.");
        }
        Review review = new Review();
        review.venue = venue;
        review.author = author;
        review.rating = rating;
        review.text = body.isEmpty() ? null : body;
        reviews.persist(review);
        return review;
    }

    /** Chi può chiamarlo (solo i moderatori) è controllato dalla resource. */
    @Transactional
    public void delete(Long venueId, Long reviewId) {
        Review review = reviews.findByIdOptional(reviewId)
                .filter(r -> r.venue.id.equals(venueId))
                .orElseThrow(() -> new NotFoundException("Recensione non trovata."));
        reviews.delete(review);
    }
}
