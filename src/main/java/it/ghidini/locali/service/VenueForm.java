package it.ghidini.locali.service;

import org.jboss.resteasy.reactive.RestForm;

/** I campi del form di creazione e modifica di un locale. */
public class VenueForm {

    @RestForm
    public String name;

    @RestForm
    public String address;

    @RestForm
    public String city;

    /** Un URL per riga (o separati da virgole). */
    @RestForm
    public String photos;

    /** Separate da virgole. */
    @RestForm
    public String categories;
}
