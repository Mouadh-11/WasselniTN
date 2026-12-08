package tn.wasselni.trip.exception;

/** Erreur metier mappee en HTTP 401 par GlobalExceptionHandler. */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
