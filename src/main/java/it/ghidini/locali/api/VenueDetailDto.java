package it.ghidini.locali.api;

import java.util.List;

/** Un locale completo di foto e recensioni. */
public record VenueDetailDto(
        Long id,
        String name,
        String address,
        String city,
        List<String> categories,
        List<String> photos,
        String createdBy,
        Double averageRating,
        long reviewCount,
        List<ReviewDto> reviews) {
}
