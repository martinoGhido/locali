package it.ghidini.locali.web;

import io.quarkus.qute.TemplateExtension;
import it.ghidini.locali.entity.Review;
import it.ghidini.locali.repository.RatingSummary;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Metodi di formattazione usabili nei template, ad esempio {rating.stars}. */
@TemplateExtension
public class TemplateExtensions {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ITALIAN);

    static String stars(RatingSummary rating) {
        return stars((int) Math.round(rating.average()));
    }

    static String stars(Review review) {
        return stars(review.rating);
    }

    /** Voto medio con una cifra decimale, alla italiana: "4,5". */
    static String formatted(RatingSummary rating) {
        return String.format(Locale.ITALIAN, "%.1f", rating.average());
    }

    static String formatted(LocalDateTime date) {
        return date.format(DATE);
    }

    private static String stars(int value) {
        return "★".repeat(value) + "☆".repeat(5 - value);
    }
}
