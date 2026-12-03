package it.ghidini.locali;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Le regole di sicurezza dell'app. L'identità arriva sempre dalla sessione:
 * nessun form chiede più "il tuo ID".
 */
@QuarkusTest
class PermissionsTest {

    @Test
    void unUtenteLoggatoPuoAggiungereUnLocale() {
        Session mario = Session.login("mario");
        String location = mario.form()
                .formParam("name", "Bar Centrale")
                .formParam("city", "verona")
                .formParam("categories", "Bar, Aperitivo, bar")
                .post("/venues/new")
                .then().statusCode(303)
                .header("Location", matchesPattern(".*/venues/\\d+"))
                .extract().header("Location");

        given().get(location)
                .then().statusCode(200)
                .body(containsString("Bar Centrale"), containsString("Verona"),
                        containsString(">aperitivo<"), containsString("Aggiunto da <strong>mario</strong>"));
    }

    @Test
    void unLocaleSenzaNomeVieneRifiutato() {
        Session mario = Session.login("mario");
        mario.form()
                .formParam("name", "   ")
                .formParam("city", "Milano")
                .post("/venues/new")
                .then().statusCode(400)
                .body(containsString("Il nome è obbligatorio"));
    }

    @Test
    void unFormSenzaTokenCsrfVieneRifiutato() {
        Session mario = Session.login("mario");
        given().redirects().follow(false)
                .cookie(Session.SESSION, mario.sessionCookie())
                .contentType("application/x-www-form-urlencoded")
                .formParam("name", "Locale fantasma")
                .formParam("city", "Milano")
                .post("/venues/new")
                .then().statusCode(400);
    }

    @Test
    void nonSiPuoModificareIlLocaleDiUnAltroUtente() {
        long osteria = Venues.idOf("Osteria dei Portici"); // aggiunta da mario
        Session luca = Session.login("luca");

        luca.get().get("/venues/" + osteria + "/edit").then().statusCode(403);
        luca.form()
                .formParam("name", "Osteria rubata")
                .formParam("city", "Bologna")
                .post("/venues/" + osteria + "/edit")
                .then().statusCode(403);
    }

    @Test
    void ilCreatoreEIModeratoriPossonoModificareUnLocale() {
        long osteria = Venues.idOf("Osteria dei Portici");

        Session.login("mario").get().get("/venues/" + osteria + "/edit").then().statusCode(200);
        Session.login("giulia").form()
                .formParam("name", "Osteria dei Portici")
                .formParam("city", "Bologna")
                .formParam("address", "Via Zamboni 10")
                .post("/venues/" + osteria + "/edit")
                .then().statusCode(303);

        given().get("/venues/" + osteria).then().body(containsString("Via Zamboni 10"));
    }

    @Test
    void unUtenteNonPuoEliminareRecensioni() {
        long pizzeria = Venues.idOf("Pizzeria Vesuvio");
        long review = given().get("/api/venues/" + pizzeria).jsonPath().getLong("reviews[0].id");

        Session.login("mario").form()
                .post("/venues/" + pizzeria + "/reviews/" + review + "/delete")
                .then().statusCode(403);
    }

    @Test
    void unModeratorePuoEliminareRecensioni() {
        long trattoria = Venues.idOf("Trattoria del Ponte");
        Session luca = Session.login("luca");
        luca.form()
                .formParam("rating", "1")
                .formParam("text", "Recensione da eliminare")
                .post("/venues/" + trattoria + "/reviews")
                .then().statusCode(303);
        long review = given().get("/api/venues/" + trattoria).jsonPath().getLong("reviews[0].id");

        Session.login("giulia").form()
                .post("/venues/" + trattoria + "/reviews/" + review + "/delete")
                .then().statusCode(303);

        given().get("/venues/" + trattoria).then().body(not(containsString("Recensione da eliminare")));
    }

    @Test
    void unVotoFuoriScalaVieneRifiutato() {
        long caffe = Venues.idOf("Caffè Lumière");
        Session.login("luca").form()
                .formParam("rating", "7")
                .post("/venues/" + caffe + "/reviews")
                .then().statusCode(400)
                .body(containsString("Scegli un voto da 1 a 5"));
    }

    @Test
    void ilPannelloModeratoriERiservato() {
        Session.login("mario").get().get("/moderator").then().statusCode(403);
        Session.login("giulia").get().get("/moderator")
                .then().statusCode(200)
                .body(containsString("Promuovi a moderatore"));
    }

    @Test
    void unModeratorePuoPromuovereUnUtente() {
        Session.anonymousForm()
                .formParam("username", "anna")
                .formParam("password", "password-di-anna")
                .post("/register")
                .then().statusCode(303);
        Session.login("anna", "password-di-anna").get().get("/moderator").then().statusCode(403);

        // L'id di anna si legge dal form "Promuovi" nella sua riga del pannello
        Session giulia = Session.login("giulia");
        Matcher row = Pattern.compile("<th scope=\"row\">anna</th>.*?/moderator/users/(\\d+)/promote", Pattern.DOTALL)
                .matcher(giulia.get().get("/moderator").asString());
        assertTrue(row.find(), "anna non compare nel pannello");

        giulia.form().post("/moderator/users/" + row.group(1) + "/promote").then().statusCode(303);
        Session.login("anna", "password-di-anna").get().get("/moderator").then().statusCode(200);
    }
}
