package tn.wasselni.trip.repository;

import tn.wasselni.trip.model.Trip;
import tn.wasselni.trip.model.TripStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    @Query("SELECT t FROM Trip t WHERE "
        + "(:originLike IS NULL OR LOWER(t.origin) LIKE :originLike) AND "
        + "(:destinationLike IS NULL OR LOWER(t.destination) LIKE :destinationLike) AND "
        + "(:departureDate IS NULL OR t.departureDate = :departureDate) AND "
        + "(:minSeats IS NULL OR t.seatsAvailable >= :minSeats) AND "
        + "(:status IS NULL OR t.status = :status)")
    Page<Trip> findWithFilters(
        @Param("originLike") String originLike,
        @Param("destinationLike") String destinationLike,
        @Param("departureDate") LocalDate departureDate,
        @Param("minSeats") Integer minSeats,
        @Param("status") TripStatus status,
        Pageable pageable);

    List<Trip> findByDriverIdOrderByCreatedAtDesc(Long driverId);

    /** Verrou pessimiste : evite que deux reservations simultanees prennent la derniere place */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Trip t WHERE t.id = :id")
    Optional<Trip> findByIdForUpdate(@Param("id") Long id);
}
