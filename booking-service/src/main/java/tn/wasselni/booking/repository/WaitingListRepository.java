package tn.wasselni.booking.repository;

import tn.wasselni.booking.model.WaitingListEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WaitingListRepository extends JpaRepository<WaitingListEntry, Long> {

    List<WaitingListEntry> findByTripIdOrderByPosition(Long tripId);

    boolean existsByTripIdAndUserId(Long tripId, Long userId);

    Optional<WaitingListEntry> findByTripIdAndUserId(Long tripId, Long userId);

    List<WaitingListEntry> findByUserIdOrderByJoinedAtDesc(Long userId);

    @Query("SELECT COALESCE(MAX(w.position), 0) FROM WaitingListEntry w WHERE w.tripId = :tripId")
    Integer findMaxPositionByTripId(@Param("tripId") Long tripId);
}
