package tn.wasselni.booking.exception;

/** Erreur metier mappee en HTTP 403 par GlobalExceptionHandler. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
