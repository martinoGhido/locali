package it.ghidini.locali.exception;

/** L'utente è autenticato ma non può fare questa operazione: diventa una risposta 403. */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
