package tn.wasselni.tracking.service;

import tn.wasselni.tracking.client.NotificationGrpcClient;
import tn.wasselni.tracking.model.TrackingState;
import tn.wasselni.tracking.repository.TrackingRepository;
import tn.wasselni.tracking.util.Geo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.wasselni.grpc.tracking.PositionUpdate;
import tn.wasselni.grpc.tracking.StartTrackingRequest;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    private static final DateTimeFormatter HOUR_FORMAT =
        DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Africa/Tunis"));

    private final TrackingRepository repository;
    private final NotificationGrpcClient notifications;

    @Value("${tracking.default-speed-kmh}")
    private double defaultSpeedKmh;

    @Value("${tracking.delay-threshold-minutes}")
    private long delayThresholdMinutes;

    public TrackingState start(StartTrackingRequest r) {
        if (r.getTripId() <= 0) {
            throw new IllegalArgumentException("trip_id invalide");
        }
        validateCoordinates(r.getDestLat(), r.getDestLng());

        TrackingState s = new TrackingState();
        s.setTripId(r.getTripId());
        s.setActive(true);
        s.setDriverId(r.getDriverId());
        s.setOrigin(r.getOrigin());
        s.setDestination(r.getDestination());
        s.setDestLat(r.getDestLat());
        s.setDestLng(r.getDestLng());
        s.setPlannedArrivalEpoch(r.getPlannedArrivalEpoch());
        s.setPassengerIds(r.getPassengerIdsList());
        s.setEtaEpoch(r.getPlannedArrivalEpoch());
        s.setLastUpdateEpoch(Instant.now().getEpochSecond());
        repository.save(s);
        log.info("Suivi demarre pour le trajet {} ({} passagers)", s.getTripId(), s.getPassengerIds().size());
        return s;
    }

    /** Recoit une position GPS, recalcule l'heure d'arrivee estimee et detecte les retards. */
    public TrackingState updatePosition(PositionUpdate p) {
        TrackingState s = repository.find(p.getTripId())
            .orElseThrow(() -> new NoSuchElementException("Aucun suivi pour le trajet " + p.getTripId()));
        if (!s.isActive()) {
            throw new IllegalStateException("Le suivi du trajet " + p.getTripId() + " est termine");
        }
        validateCoordinates(p.getLat(), p.getLng());

        long now = Instant.now().getEpochSecond();
        double distanceKm = Geo.haversineKm(p.getLat(), p.getLng(), s.getDestLat(), s.getDestLng());
        double speed = p.getSpeedKmh() > 5 ? p.getSpeedKmh() : defaultSpeedKmh;
        long eta = now + Math.round(distanceKm / speed * 3600);
        long delay = s.getPlannedArrivalEpoch() > 0
            ? Math.max(0, (eta - s.getPlannedArrivalEpoch()) / 60)
            : 0;

        s.setHasPosition(true);
        s.setLat(p.getLat());
        s.setLng(p.getLng());
        s.setSpeedKmh(p.getSpeedKmh());
        s.setDistanceRemainingKm(distanceKm);
        s.setEtaEpoch(eta);
        s.setDelayMinutes(delay);
        s.setLastUpdateEpoch(now);

        // Alerte au premier seuil depasse, puis a chaque nouveau palier de retard
        if (delay >= delayThresholdMinutes && delay >= s.getLastAlertDelay() + delayThresholdMinutes) {
            alertPassengers(s);
            s.setLastAlertDelay(delay);
        }
        repository.save(s);
        return s;
    }

    public TrackingState status(long tripId) {
        return repository.find(tripId)
            .orElseThrow(() -> new NoSuchElementException("Aucun suivi pour le trajet " + tripId));
    }

    public TrackingState stop(long tripId) {
        TrackingState s = status(tripId);
        s.setActive(false);
        repository.save(s);
        log.info("Suivi termine pour le trajet {}", tripId);
        return s;
    }

    private void alertPassengers(TrackingState s) {
        Map<String, String> data = Map.of(
            "tripId", String.valueOf(s.getTripId()),
            "origin", s.getOrigin(),
            "destination", s.getDestination(),
            "delayMinutes", String.valueOf(s.getDelayMinutes()),
            "eta", HOUR_FORMAT.format(Instant.ofEpochSecond(s.getEtaEpoch()))
        );
        for (Long passengerId : s.getPassengerIds()) {
            notifications.send(passengerId, "TRIP_DELAY_ALERT", data);
        }
        log.info("Alerte de retard ({} min) envoyee a {} passagers pour le trajet {}",
            s.getDelayMinutes(), s.getPassengerIds().size(), s.getTripId());
    }

    private void validateCoordinates(double lat, double lng) {
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new IllegalArgumentException("Coordonnees GPS invalides");
        }
    }
}
