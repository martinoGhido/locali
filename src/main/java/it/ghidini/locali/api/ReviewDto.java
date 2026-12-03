package it.ghidini.locali.api;

import java.time.LocalDateTime;

public record ReviewDto(Long id, String author, int rating, String text, LocalDateTime createdAt) {
}
