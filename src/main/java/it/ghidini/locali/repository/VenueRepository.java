package it.ghidini.locali.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import it.ghidini.locali.entity.Venue;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class VenueRepository implements PanacheRepository<Venue> {

    /** Locali la cui città contiene il testo cercato, senza distinguere maiuscole e minuscole. */
    public List<Venue> searchByCity(String city) {
        if (city == null || city.isBlank()) {
            return listAll(Sort.by("city").and("name"));
        }
        return list("lower(city) like ?1", Sort.by("city").and("name"),
                "%" + city.trim().toLowerCase() + "%");
    }
}
