package tn.wasselni.trip.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** Appel interne Trip -> Booking : passagers confirmes d'un trajet. */
@Slf4j
@Component
public class BookingClient {

    private final RestClient client;

    public BookingClient(@Value("${services.booking.url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    /**
     * Si Booking est indisponible, le suivi demarre quand meme (sans alertes de retard
     * pour les passagers) plutot que de bloquer le conducteur.
     */
    public List<Long> confirmedPassengerIds(Long tripId) {
        try {
            Long[] ids = client.get()
                .uri("/internal/reservations/trip/{id}/passengers", tripId)
                .retrieve().body(Long[].class);
            return ids == null ? List.of() : List.of(ids);
        } catch (RestClientException e) {
            log.warn("Booking Service injoignable, aucun passager a prevenir pour le trajet {} : {}", tripId, e.getMessage());
            return List.of();
        }
    }
}
