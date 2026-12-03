package it.ghidini.locali.exception;

/** Dati inseriti dall'utente non validi: il form viene mostrato di nuovo con il messaggio. */
public class InvalidInputException extends RuntimeException {

    public InvalidInputException(String message) {
        super(message);
    }
}
