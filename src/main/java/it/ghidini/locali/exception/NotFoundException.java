package it.ghidini.locali.exception;

/** La risorsa richiesta non esiste: diventa una risposta 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
