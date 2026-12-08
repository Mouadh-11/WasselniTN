package tn.wasselni.trip.service;

import tn.wasselni.trip.client.BookingClient;
import tn.wasselni.trip.client.TrackingGrpcClient;
import tn.wasselni.trip.dto.request.PositionRequest;
import tn.wasselni.trip.dto.request.StartTripRequest;
import tn.wasselni.trip.dto.response.TrackingResponse;
import tn.wasselni.trip.exception.ForbiddenException;
import tn.wasselni.trip.exception.ResourceNotFoundException;
import tn.wasselni.trip.model.Trip;
import tn.wasselni.trip.model.TripStatus;
import tn.wasselni.trip.repository.TripRepository;
import tn.wasselni.trip.security.AuthUser;
import tn.wasselni.trip.util.CityCoordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.wasselni.grpc.tracking.StartTrackingRequest;
import tn.wasselni.grpc.tracking.TrackingStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Cycle de vie du suivi : demarrer, envoyer une position, terminer (gRPC vers Tracking). */
@Service
@RequiredArgsConstructor
public class TripTrackingService {

    /** Vitesse moyenne et coefficient de detour utilises pour estimer la duree prevue */
    private static final double AVERAGE_SPEED_KMH = 80.0;
    private static final double ROAD_FACTOR = 1.25;

    private final TripRepository tripRepository;
    private final TrackingGrpcClient tracking;
    private final BookingClient booking;

    @Transactional
    public TrackingResponse start(Long tripId, AuthUser user, StartTripRequest request) {
        Trip trip = findOwned(tripId, user);
        if (trip.getStatus() == TripStatus.IN_PROGRESS) {
            throw new IllegalStateException("Ce trajet est déjà en cours");
        }
        if (trip.getStatus() == TripStatus.CANCELLED || trip.getStatus() == TripStatus.COMPLETED) {
            throw new IllegalStateException("Ce trajet ne peut plus être démarré (statut : " + trip.getStatus() + ")");
        }

        double[] destination = resolveDestination(trip, request);
        long durationMinutes = resolveDuration(trip, destination, request);
        long plannedArrival = Instant.now().getEpochSecond() + durationMinutes * 60;
        List<Long> passengers = booking.confirmedPassengerIds(tripId);

        TrackingStatus status = tracking.start(StartTrackingRequest.newBuilder()
            .setTripId(tripId)
            .setDriverId(user.id())
            .setOrigin(trip.getOrigin())
            .setDestination(trip.getDestination())
            .setDestLat(destination[0])
            .setDestLng(destination[1])
            .setPlannedArrivalEpoch(plannedArrival)
            .addAllPassengerIds(passengers)
            .build());

        trip.setStatus(TripStatus.IN_PROGRESS);
        tripRepository.save(trip);
        return toResponse(status);
    }

    public TrackingResponse sendPosition(Long tripId, AuthUser user, PositionRequest request) {
        Trip trip = findOwned(tripId, user);
        if (trip.getStatus() != TripStatus.IN_PROGRESS) {
            throw new IllegalStateException("Le trajet n'a pas démarré");
        }
        double speed = request.getSpeedKmh() == null ? 0 : request.getSpeedKmh();
        return toResponse(tracking.updatePosition(tripId, request.getLat(), request.getLng(), speed));
    }

    public TrackingResponse status(Long tripId) {
        return toResponse(tracking.status(tripId));
    }

    @Transactional
    public void finish(Long tripId, AuthUser user) {
        Trip trip = findOwned(tripId, user);
        if (trip.getStatus() != TripStatus.IN_PROGRESS) {
            throw new IllegalStateException("Le trajet n'est pas en cours");
        }
        try {
            tracking.stop(tripId);
        } catch (ResourceNotFoundException ignored) {
            // pas de suivi en cache (expire) : on termine quand meme le trajet
        }
        trip.setStatus(TripStatus.COMPLETED);
        tripRepository.save(trip);
    }

    // ───────────── helpers ─────────────

    private Trip findOwned(Long tripId, AuthUser user) {
        Trip trip = tripRepository.findById(tripId)
            .orElseThrow(() -> new ResourceNotFoundException("Trajet " + tripId + " introuvable"));
        if (!trip.getDriverId().equals(user.id())) {
            throw new ForbiddenException("Vous n'êtes pas le conducteur de ce trajet");
        }
        return trip;
    }

    private double[] resolveDestination(Trip trip, StartTripRequest request) {
        if (request != null && request.getDestinationLat() != null && request.getDestinationLng() != null) {
            return new double[]{request.getDestinationLat(), request.getDestinationLng()};
        }
        return CityCoordinates.find(trip.getDestination()).orElseThrow(() -> new IllegalArgumentException(
            "Ville d'arrivée inconnue (" + trip.getDestination() + ") : fournissez destinationLat et destinationLng"));
    }

    private long resolveDuration(Trip trip, double[] destination, StartTripRequest request) {
        if (request != null && request.getEstimatedDurationMinutes() != null) {
            return request.getEstimatedDurationMinutes();
        }
        Optional<double[]> origin = CityCoordinates.find(trip.getOrigin());
        if (origin.isEmpty()) {
            throw new IllegalArgumentException(
                "Ville de départ inconnue (" + trip.getOrigin() + ") : fournissez estimatedDurationMinutes");
        }
        double km = CityCoordinates.distanceKm(origin.get()[0], origin.get()[1], destination[0], destination[1]);
        return Math.max(10, Math.round(km * ROAD_FACTOR / AVERAGE_SPEED_KMH * 60));
    }

    private TrackingResponse toResponse(TrackingStatus s) {
        TrackingResponse r = new TrackingResponse();
        r.setTripId(s.getTripId());
        r.setActive(s.getActive());
        r.setLat(s.getLat());
        r.setLng(s.getLng());
        r.setDistanceRemainingKm(s.getDistanceRemainingKm());
        r.setEta(s.getEtaEpoch() > 0 ? Instant.ofEpochSecond(s.getEtaEpoch()).toString() : null);
        r.setPlannedArrival(s.getPlannedArrivalEpoch() > 0
            ? Instant.ofEpochSecond(s.getPlannedArrivalEpoch()).toString() : null);
        r.setDelayMinutes(s.getDelayMinutes());
        r.setDelayed(s.getDelayed());
        r.setLastUpdateEpoch(s.getLastUpdateEpoch());
        return r;
    }
}
