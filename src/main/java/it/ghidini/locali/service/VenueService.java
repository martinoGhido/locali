package it.ghidini.locali.service;

import it.ghidini.locali.entity.User;
import it.ghidini.locali.entity.Venue;
import it.ghidini.locali.exception.AccessDeniedException;
import it.ghidini.locali.exception.InvalidInputException;
import it.ghidini.locali.exception.NotFoundException;
import it.ghidini.locali.repository.VenueRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class VenueService {

    private static final int MAX_PHOTOS = 6;
    private static final int MAX_CATEGORIES = 8;

    private final VenueRepository venues;

    public VenueService(VenueRepository venues) {
        this.venues = venues;
    }

    public List<Venue> search(String city) {
        return venues.searchByCity(city);
    }

    public Venue get(Long id) {
        return venues.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Locale non trovato."));
    }

    /** Può modificare un locale chi l'ha creato oppure un moderatore. */
    public boolean canEdit(Venue venue, User user) {
        return user != null && (user.isModerator() || venue.creator.id.equals(user.id));
    }

    @Transactional
    public Venue create(VenueForm form, User creator) {
        Venue venue = new Venue();
        venue.creator = creator;
        apply(form, venue);
        venues.persist(venue);
        return venue;
    }

    @Transactional
    public Venue update(Long id, VenueForm form, User user) {
        Venue venue = get(id);
        if (!canEdit(venue, user)) {
            throw new AccessDeniedException("Puoi modificare solo i locali che hai aggiunto tu.");
        }
        apply(form, venue);
        return venue;
    }

    /** Valida il form e copia i valori nel locale. */
    private void apply(VenueForm form, Venue venue) {
        String name = trim(form.name);
        String city = trim(form.city);
        if (name.isEmpty() || name.length() > 100) {
            throw new InvalidInputException("Il nome è obbligatorio (massimo 100 caratteri).");
        }
        if (city.isEmpty() || city.length() > 100) {
            throw new InvalidInputException("La città è obbligatoria (massimo 100 caratteri).");
        }
        String address = trim(form.address);
        if (address.length() > 200) {
            throw new InvalidInputException("L'indirizzo può avere al massimo 200 caratteri.");
        }

        List<String> photos = split(form.photos, "[,\\n]");
        if (photos.size() > MAX_PHOTOS) {
            throw new InvalidInputException("Puoi inserire al massimo " + MAX_PHOTOS + " foto.");
        }
        for (String url : photos) {
            if (!url.matches("https?://\\S{1,490}")) {
                throw new InvalidInputException("Ogni foto deve essere un indirizzo che inizia con http:// o https://");
            }
        }

        List<String> categories = split(form.categories, ",").stream()
                .map(c -> c.toLowerCase(Locale.ITALIAN))
                .distinct()
                .toList();
        if (categories.size() > MAX_CATEGORIES || categories.stream().anyMatch(c -> c.length() > 50)) {
            throw new InvalidInputException("Puoi inserire al massimo " + MAX_CATEGORIES + " categorie, di massimo 50 caratteri.");
        }

        venue.name = name;
        venue.city = capitalize(city);
        venue.address = address.isEmpty() ? null : address;
        venue.photos.clear();
        venue.photos.addAll(photos);
        venue.categories.clear();
        venue.categories.addAll(categories);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static List<String> split(String value, String separator) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(separator))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** "milano" e "MILANO" diventano "Milano", così la stessa città non compare scritta in modi diversi. */
    private static String capitalize(String city) {
        String lower = city.toLowerCase(Locale.ITALIAN);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
