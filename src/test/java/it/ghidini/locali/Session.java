package it.ghidini.locali;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Un utente loggato nei test: cookie di sessione + token CSRF, come in un browser. */
record Session(String sessionCookie, String csrfToken) {

    static final String SESSION = "locali-sessione";
    static final String CSRF = "csrf-token";

    /** Login con la password degli account di prova. */
    static Session login(String username) {
        return login(username, DemoData.DEMO_PASSWORD);
    }

    static Session login(String username, String password) {
        Response login = given()
                .redirects().follow(false)
                .contentType(ContentType.URLENC)
                .formParam("j_username", username)
                .formParam("j_password", password)
                .post("/j_security_check");
        String session = login.getCookie(SESSION);
        assertNotNull(session, "login di " + username + " fallito");
        // Una pagina con un form imposta il cookie CSRF
        String csrf = given().cookie(SESSION, session).get("/").getCookie(CSRF);
        assertNotNull(csrf, "token CSRF mancante");
        return new Session(session, csrf);
    }

    /** Un visitatore non loggato: ha solo il token CSRF preso dalla pagina di registrazione. */
    static RequestSpecification anonymousForm() {
        String csrf = given().get("/register").getCookie(CSRF);
        assertNotNull(csrf, "token CSRF mancante");
        return given()
                .redirects().follow(false)
                .cookie(CSRF, csrf)
                .contentType(ContentType.URLENC)
                .formParam(CSRF, csrf);
    }

    /** Una POST di un form, con sessione e token CSRF. */
    RequestSpecification form() {
        return given()
                .redirects().follow(false)
                .cookie(SESSION, sessionCookie)
                .cookie(CSRF, csrfToken)
                .contentType(ContentType.URLENC)
                .formParam(CSRF, csrfToken);
    }

    RequestSpecification get() {
        return given().redirects().follow(false).cookie(SESSION, sessionCookie);
    }
}
