package tn.wasselni.booking.exception;

/** Erreur metier mappee en HTTP 404 par GlobalExceptionHandler. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
