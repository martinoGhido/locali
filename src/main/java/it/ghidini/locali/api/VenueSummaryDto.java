package it.ghidini.locali.api;

import java.util.List;

/** Un locale nell'elenco dell'API. {@code averageRating} è null se non ha recensioni. */
public record VenueSummaryDto(
        Long id,
        String name,
        String address,
        String city,
        List<String> categories,
        Double averageRating,
        long reviewCount) {
}
