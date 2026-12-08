package tn.wasselni.trip.service;

import tn.wasselni.trip.dto.request.TripRequest;
import tn.wasselni.trip.dto.request.TripStatusRequest;
import tn.wasselni.trip.dto.response.TripResponse;
import tn.wasselni.trip.exception.ForbiddenException;
import tn.wasselni.trip.exception.ResourceNotFoundException;
import tn.wasselni.trip.mapper.TripMapper;
import tn.wasselni.trip.model.Trip;
import tn.wasselni.trip.model.TripStatus;
import tn.wasselni.trip.repository.TripRepository;
import tn.wasselni.trip.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;

    // ───────────────────────── Consultation ─────────────────────────

    @Transactional(readOnly = true)
    public Page<TripResponse> findAll(String origin, String destination, LocalDate date,
                                      Integer minSeats, TripStatus status, Pageable pageable) {
        return tripRepository
            .findWithFilters(toLikePattern(origin), toLikePattern(destination), date, minSeats, status, pageable)
            .map(TripMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TripResponse getById(Long id) {
        return TripMapper.toResponse(findTrip(id));
    }

    @Transactional(readOnly = true)
    public List<TripResponse> getByDriver(Long driverId) {
        return tripRepository.findByDriverIdOrderByCreatedAtDesc(driverId)
            .stream().map(TripMapper::toResponse).toList();
    }

    // ───────────────────────── Gestion (conducteur) ─────────────────────────

    @Transactional
    public TripResponse create(AuthUser driver, TripRequest request) {
        Trip trip = Trip.builder()
            .origin(request.getOrigin())
            .destination(request.getDestination())
            .departureDate(request.getDepartureDate())
            .departureTime(request.getDepartureTime())
            .seatsAvailable(request.getSeatsAvailable())
            .seatsTotal(request.getSeatsAvailable())
            .price(request.getPrice())
            .description(request.getDescription())
            .status(TripStatus.ACTIVE)
            .driverId(driver.id())
            .driverName(driver.name())
            .build();
        return TripMapper.toResponse(tripRepository.save(trip));
    }

    @Transactional
    public TripResponse update(Long id, AuthUser user, TripRequest request) {
        Trip trip = findOwnedTrip(id, user);

        // On garde le nombre de places deja reservees : booked = total - disponibles
        int booked = trip.getSeatsTotal() - trip.getSeatsAvailable();
        int newTotal = request.getSeatsAvailable();
        if (newTotal < booked) {
            throw new IllegalStateException(
                "Impossible de descendre sous le nombre de places déjà réservées (" + booked + ")");
        }

        trip.setOrigin(request.getOrigin());
        trip.setDestination(request.getDestination());
        trip.setDepartureDate(request.getDepartureDate());
        trip.setDepartureTime(request.getDepartureTime());
        trip.setPrice(request.getPrice());
        trip.setDescription(request.getDescription());
        trip.setSeatsTotal(newTotal);
        trip.setSeatsAvailable(newTotal - booked);

        if (trip.getStatus() == TripStatus.ACTIVE && trip.getSeatsAvailable() == 0) {
            trip.setStatus(TripStatus.FULL);
        } else if (trip.getStatus() == TripStatus.FULL && trip.getSeatsAvailable() > 0) {
            trip.setStatus(TripStatus.ACTIVE);
        }
        return TripMapper.toResponse(tripRepository.save(trip));
    }

    /**
     * Suppression "logique" : le trajet passe en CANCELLED. Les reservations vivent dans le
     * Booking Service, on ne peut donc pas les supprimer en cascade comme dans le monolithe.
     */
    @Transactional
    public void delete(Long id, AuthUser user) {
        Trip trip = findOwnedTrip(id, user);
        trip.setStatus(TripStatus.CANCELLED);
        tripRepository.save(trip);
    }

    @Transactional
    public TripResponse changeStatus(Long id, AuthUser user, TripStatusRequest request) {
        Trip trip = findOwnedTrip(id, user);
        trip.setStatus(request.getStatus());
        return TripMapper.toResponse(tripRepository.save(trip));
    }

    // ───────────────────────── Appels internes (Booking Service) ─────────────────────────

    @Transactional
    public TripResponse reserveSeat(Long id) {
        Trip trip = tripRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trajet " + id + " introuvable"));
        if (trip.getStatus() != TripStatus.ACTIVE || trip.getSeatsAvailable() <= 0) {
            throw new IllegalStateException("Il n'y a plus de places disponibles");
        }
        trip.setSeatsAvailable(trip.getSeatsAvailable() - 1);
        if (trip.getSeatsAvailable() == 0) {
            trip.setStatus(TripStatus.FULL);
        }
        return TripMapper.toResponse(tripRepository.save(trip));
    }

    @Transactional
    public TripResponse releaseSeat(Long id) {
        Trip trip = tripRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trajet " + id + " introuvable"));
        trip.setSeatsAvailable(Math.min(trip.getSeatsAvailable() + 1, trip.getSeatsTotal()));
        if (trip.getStatus() == TripStatus.FULL) {
            trip.setStatus(TripStatus.ACTIVE);
        }
        return TripMapper.toResponse(tripRepository.save(trip));
    }

    // ───────────────────────── Helpers ─────────────────────────

    private Trip findTrip(Long id) {
        return tripRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Trajet " + id + " introuvable"));
    }

    private Trip findOwnedTrip(Long id, AuthUser user) {
        Trip trip = findTrip(id);
        if (!trip.getDriverId().equals(user.id())) {
            throw new ForbiddenException("Vous n'êtes pas le conducteur de ce trajet");
        }
        return trip;
    }

    private String toLikePattern(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return "%" + value.toLowerCase(Locale.ROOT).trim() + "%";
    }
}
