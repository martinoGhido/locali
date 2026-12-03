package it.ghidini.locali.web;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import it.ghidini.locali.entity.Review;
import it.ghidini.locali.entity.User;
import it.ghidini.locali.entity.Venue;
import it.ghidini.locali.repository.RatingSummary;
import it.ghidini.locali.service.VenueForm;

import java.util.List;

/**
 * Template Qute type-safe: ogni metodo corrisponde a src/main/resources/templates/{metodo}.html.
 * Quarkus controlla in fase di build che le espressioni nei template esistano davvero.
 */
@CheckedTemplate
public class Templates {

    public static native TemplateInstance home(List<VenueCard> venues, String city);

    public static native TemplateInstance venueDetail(Venue venue, RatingSummary rating, List<Review> reviews,
                                                      boolean canEdit, String error);

    public static native TemplateInstance venueForm(VenueForm form, Long venueId, String error);

    public static native TemplateInstance login(boolean error, boolean registered);

    public static native TemplateInstance register(String username, String error);

    public static native TemplateInstance moderator(List<User> users, boolean promoted);

    public static native TemplateInstance error(int status, String title, String message);

    /** Un locale nella lista, con il suo voto medio. */
    public record VenueCard(Venue venue, RatingSummary rating) {
    }
}
