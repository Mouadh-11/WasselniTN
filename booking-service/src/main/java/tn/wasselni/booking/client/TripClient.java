package tn.wasselni.booking.client;

import tn.wasselni.booking.exception.ResourceNotFoundException;
import tn.wasselni.booking.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Client REST du Trip Service (flux Booking -> Trip de la fiche). */
@Slf4j
@Component
public class TripClient {

    private final RestClient client;

    public TripClient(@Value("${services.trip.url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public TripView getTrip(Long id) {
        try {
            return client.get().uri("/api/trips/{id}", id).retrieve().body(TripView.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Trajet " + id + " introuvable");
        } catch (RestClientException e) {
            log.error("Trip Service injoignable", e);
            throw new ServiceUnavailableException("Trip Service indisponible");
        }
    }

    /** Prend une place (operation atomique cote Trip). */
    public void reserveSeat(Long id) {
        try {
            client.post().uri("/internal/trips/{id}/reserve-seat", id).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Trajet " + id + " introuvable");
        } catch (HttpClientErrorException.Conflict e) {
            throw new IllegalStateException("Il n'y a plus de places disponibles");
        } catch (RestClientException e) {
            log.error("Trip Service injoignable", e);
            throw new ServiceUnavailableException("Trip Service indisponible");
        }
    }

    /** Rend une place. */
    public void releaseSeat(Long id) {
        try {
            client.post().uri("/internal/trips/{id}/release-seat", id).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Trajet " + id + " introuvable");
        } catch (RestClientException e) {
            log.error("Trip Service injoignable", e);
            throw new ServiceUnavailableException("Trip Service indisponible");
        }
    }

    /** Version tolerante : sert a compenser une erreur sans masquer l'exception d'origine. */
    public void releaseSeatQuietly(Long id) {
        try {
            releaseSeat(id);
        } catch (RuntimeException e) {
            log.warn("Impossible de rendre la place du trajet {} : {}", id, e.getMessage());
        }
    }
}
