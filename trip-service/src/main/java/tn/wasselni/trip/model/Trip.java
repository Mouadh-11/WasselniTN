package tn.wasselni.trip.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Ancien "Post" (type OFFER uniquement). Le conducteur n'est plus une entite liee :
 * on garde son id et son nom (copie) car les utilisateurs vivent dans un autre service.
 */
@Entity
@Table(name = "trips", indexes = {
    @Index(name = "idx_trips_departure", columnList = "departure_date,origin,destination"),
    @Index(name = "idx_trips_driver", columnList = "driver_id"),
    @Index(name = "idx_trips_status", columnList = "status")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String origin;

    @Column(nullable = false, length = 120)
    private String destination;

    @Column(name = "departure_date", nullable = false)
    private LocalDate departureDate;

    @Column(name = "departure_time")
    private LocalTime departureTime;

    @Column(name = "seats_available", nullable = false)
    private int seatsAvailable;

    /** Capacite initiale, jamais modifiee par les reservations */
    @Column(name = "seats_total", nullable = false)
    private int seatsTotal;

    @Column(precision = 8, scale = 2)
    private BigDecimal price;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TripStatus status;

    /** Id du conducteur dans le User Service (pas de cle etrangere entre services) */
    @Column(name = "driver_id", nullable = false)
    private Long driverId;

    @Column(name = "driver_name", nullable = false, length = 170)
    private String driverName;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
