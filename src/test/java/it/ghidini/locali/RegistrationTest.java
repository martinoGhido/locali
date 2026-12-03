package it.ghidini.locali;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;

@QuarkusTest
class RegistrationTest {

    private static io.restassured.response.ValidatableResponse register(String username, String password) {
        return Session.anonymousForm()
                .formParam("username", username)
                .formParam("password", password)
                .post("/register")
                .then();
    }

    @Test
    void dopoLaRegistrazioneSiPuoAccedere() {
        register("sofia", "una-password-lunga")
                .statusCode(303)
                .header("Location", containsString("/login?registered=true"));
        Session.login("sofia", "una-password-lunga");
    }

    @Test
    void unoUsernameGiaUsatoVieneRifiutato() {
        register("Mario", "password-qualsiasi")
                .statusCode(400)
                .body(containsString("già in uso"));
    }

    @Test
    void unaPasswordCortaVieneRifiutata() {
        register("nuovo_utente", "corta")
                .statusCode(400)
                .body(containsString("almeno 8 caratteri"));
    }
}
