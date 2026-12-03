package it.ghidini.locali.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venues")
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 100)
    public String name;

    @Column(length = 200)
    public String address;

    @Column(nullable = false, length = 100)
    public String city;

    // Poche voci per locale: si caricano insieme al locale
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "venue_photos", joinColumns = @JoinColumn(name = "venue_id"))
    @OrderColumn(name = "position")
    @Column(name = "photo_url", length = 500)
    public List<String> photos = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "venue_categories", joinColumns = @JoinColumn(name = "venue_id"))
    @OrderColumn(name = "position")
    @Column(name = "category", length = 50)
    public List<String> categories = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "creator_id")
    public User creator;
}
