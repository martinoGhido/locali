package it.ghidini.locali;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** Trova l'id di un locale dei dati di prova tramite l'API. */
final class Venues {

    private Venues() {
    }

    static long idOf(String name) {
        List<Map<String, Object>> venues = given().get("/api/venues").jsonPath().getList("$");
        return venues.stream()
                .filter(v -> name.equals(v.get("name")))
                .map(v -> ((Number) v.get("id")).longValue())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Locale non trovato: " + name));
    }
}
