package tn.wasselni.booking.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(
    name = "waiting_list",
    indexes = {
        @Index(name = "idx_wl_trip", columnList = "trip_id"),
        @Index(name = "idx_wl_user", columnList = "user_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_wl_trip_user", columnNames = {"trip_id", "user_id"})
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WaitingListEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Position dans la file (1 = premier a etre promu) */
    @Column(name = "queue_position", nullable = false)
    private Integer position;

    // ── copie du trajet (pour l'affichage) ──
    @Column(name = "driver_name", length = 170)
    private String driverName;

    @Column(length = 120)
    private String origin;

    @Column(length = 120)
    private String destination;

    @Column(name = "departure_date")
    private LocalDate departureDate;

    @Column(name = "departure_time")
    private LocalTime departureTime;

    @CreationTimestamp
    @Column(name = "joined_at", updatable = false)
    private LocalDateTime joinedAt;
}
