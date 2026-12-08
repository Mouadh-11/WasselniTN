package tn.wasselni.booking.exception;

/** Erreur metier mappee en HTTP 401 par GlobalExceptionHandler. */
public class UnauthenticatedException extends RuntimeException {
    public UnauthenticatedException(String message) {
        super(message);
    }
}
