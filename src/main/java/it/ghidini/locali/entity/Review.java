package it.ghidini.locali.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "review_text", length = 2000)
    public String text;

    @Column(nullable = false)
    public int rating;

    @ManyToOne(optional = false)
    @JoinColumn(name = "venue_id")
    public Venue venue;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    public User author;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
}
