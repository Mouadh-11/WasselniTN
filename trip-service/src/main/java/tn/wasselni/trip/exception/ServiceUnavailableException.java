package tn.wasselni.trip.exception;

/** Erreur metier mappee en HTTP 503 par GlobalExceptionHandler. */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
