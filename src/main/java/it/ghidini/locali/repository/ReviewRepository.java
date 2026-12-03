package it.ghidini.locali.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import it.ghidini.locali.entity.Review;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ReviewRepository implements PanacheRepository<Review> {

    public List<Review> findByVenue(Long venueId) {
        return list("venue.id", Sort.descending("createdAt"), venueId);
    }

    public RatingSummary summaryOf(Long venueId) {
        Object[] row = getEntityManager()
                .createQuery("select avg(r.rating), count(r) from Review r where r.venue.id = :id", Object[].class)
                .setParameter("id", venueId)
                .getSingleResult();
        long count = (Long) row[1];
        return count == 0 ? RatingSummary.NONE : new RatingSummary((Double) row[0], count);
    }

    /** Voto medio e numero di recensioni di tutti i locali, con una sola query. */
    public Map<Long, RatingSummary> summaryByVenue() {
        Map<Long, RatingSummary> result = new HashMap<>();
        getEntityManager()
                .createQuery("select r.venue.id, avg(r.rating), count(r) from Review r group by r.venue.id", Object[].class)
                .getResultList()
                .forEach(row -> result.put((Long) row[0], new RatingSummary((Double) row[1], (Long) row[2])));
        return result;
    }
}
