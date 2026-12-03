package it.ghidini.locali;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

@QuarkusTest
class PublicPagesTest {

    @Test
    void laHomeElencaILocaliSenzaLogin() {
        given().get("/")
                .then().statusCode(200)
                .body(containsString("Trattoria del Ponte"), containsString("Caffè Lumière"));
    }

    @Test
    void laRicercaPerCittaNonDistingueMaiuscole() {
        given().queryParam("city", "MILANO").get("/")
                .then().statusCode(200)
                .body(containsString("Trattoria del Ponte"), containsString("Pizzeria Vesuvio"),
                        not(containsString("Caffè Lumière")));
    }

    @Test
    void ilDettaglioDiUnLocaleEPubblico() {
        given().get("/venues/" + Venues.idOf("Caffè Lumière"))
                .then().statusCode(200)
                .body(containsString("bicerin"), containsString("Accedi</a> o"));
    }

    @Test
    void unLocaleInesistenteDa404() {
        given().get("/venues/999999")
                .then().statusCode(404)
                .body(containsString("Locale non trovato"));
    }

    @Test
    void aggiungereUnLocaleSenzaLoginRimandaAlLogin() {
        given().redirects().follow(false).get("/venues/new")
                .then().statusCode(302)
                .header("Location", containsString("/login"));
    }

    @Test
    void lApiRestituisceILocaliInJson() {
        given().queryParam("city", "torino").get("/api/venues")
                .then().statusCode(200)
                .contentType("application/json")
                .body("size()", is(1))
                .body("[0].name", is("Caffè Lumière"))
                .body("[0].averageRating", is(5.0f))
                .body("[0].reviewCount", is(1));
    }

    @Test
    void lApiNonEsponeDatiSensibiliERisponde404InJson() {
        given().get("/api/venues/" + Venues.idOf("Caffè Lumière"))
                .then().statusCode(200)
                .body("createdBy", is("giulia"))
                .body(not(containsString("password")));
        given().get("/api/venues/999999")
                .then().statusCode(404)
                .contentType("application/json")
                .body("error", is("Locale non trovato."));
    }

    @Test
    void unaPasswordSbagliataNonFaEntrare() {
        given().redirects().follow(false)
                .contentType("application/x-www-form-urlencoded")
                .formParam("j_username", "mario")
                .formParam("j_password", "sbagliata")
                .post("/j_security_check")
                .then().statusCode(302)
                .header("Location", containsString("/login?error=true"));
    }
}
