package tn.wasselni.booking.repository;

import tn.wasselni.booking.model.Reservation;
import tn.wasselni.booking.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByPassengerIdOrderByCreatedAtDesc(Long passengerId);

    List<Reservation> findByDriverIdOrderByCreatedAtDesc(Long driverId);

    List<Reservation> findByTripIdAndStatus(Long tripId, ReservationStatus status);

    boolean existsByTripIdAndPassengerIdAndStatusIn(Long tripId, Long passengerId, Collection<ReservationStatus> statuses);

    long countByDriverIdAndStatus(Long driverId, ReservationStatus status);
}
