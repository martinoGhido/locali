package it.ghidini.locali;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.arc.profile.UnlessBuildProfile;
import io.quarkus.runtime.StartupEvent;
import it.ghidini.locali.entity.Review;
import it.ghidini.locali.entity.Role;
import it.ghidini.locali.entity.User;
import it.ghidini.locali.entity.Venue;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Dati di prova caricati a ogni avvio in dev e test (non in produzione),
 * così l'app si può provare subito con gli account del README.
 */
@ApplicationScoped
@UnlessBuildProfile("prod")
public class DemoData {

    public static final String DEMO_PASSWORD = "password";

    private final EntityManager em;

    public DemoData(EntityManager em) {
        this.em = em;
    }

    @Transactional
    void onStart(@Observes StartupEvent event) {
        User giulia = user("giulia", Role.MODERATOR);
        User mario = user("mario", Role.USER);
        User luca = user("luca", Role.USER);

        Venue trattoria = venue("Trattoria del Ponte", "Via Roma 12", "Milano", mario,
                List.of("trattoria", "cucina milanese"));
        Venue pizzeria = venue("Pizzeria Vesuvio", "Corso Buenos Aires 40", "Milano", luca,
                List.of("pizzeria"));
        Venue caffe = venue("Caffè Lumière", "Piazza Castello 3", "Torino", giulia,
                List.of("caffetteria", "colazione"));
        Venue osteria = venue("Osteria dei Portici", "Via Zamboni 8", "Bologna", mario,
                List.of("osteria", "tortellini"));

        review(trattoria, luca, 5, "Cotoletta perfetta e servizio gentile. Ci torno di sicuro.", 9);
        review(trattoria, giulia, 4, "Ottimo risotto, un po' di attesa il sabato sera.", 4);
        review(pizzeria, mario, 3, "Pizza buona ma il locale è molto rumoroso.", 6);
        review(caffe, mario, 5, "Il miglior bicerin che abbia mai bevuto.", 2);
        review(osteria, luca, 4, null, 1);
    }

    private User user(String username, String role) {
        User user = new User();
        user.username = username;
        user.password = BcryptUtil.bcryptHash(DEMO_PASSWORD);
        user.role = role;
        em.persist(user);
        return user;
    }

    private Venue venue(String name, String address, String city, User creator, List<String> categories) {
        Venue venue = new Venue();
        venue.name = name;
        venue.address = address;
        venue.city = city;
        venue.creator = creator;
        venue.categories.addAll(categories);
        em.persist(venue);
        return venue;
    }

    private void review(Venue venue, User author, int rating, String text, int daysAgo) {
        Review review = new Review();
        review.venue = venue;
        review.author = author;
        review.rating = rating;
        review.text = text;
        review.createdAt = LocalDateTime.now().minusDays(daysAgo);
        em.persist(review);
    }
}
