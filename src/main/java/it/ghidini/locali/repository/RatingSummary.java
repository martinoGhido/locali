package it.ghidini.locali.repository;

/** Voto medio e numero di recensioni di un locale. */
public record RatingSummary(double average, long count) {

    public static final RatingSummary NONE = new RatingSummary(0, 0);

    public boolean hasReviews() {
        return count > 0;
    }
}
