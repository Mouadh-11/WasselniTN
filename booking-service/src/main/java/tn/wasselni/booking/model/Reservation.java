package tn.wasselni.booking.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Reservation. Plus de @ManyToOne vers Post/User (ils vivent dans d'autres services) :
 * on stocke les identifiants + une copie des infos utiles du trajet au moment de la reservation.
 */
@Entity
@Table(name = "reservations", indexes = {
    @Index(name = "idx_res_trip", columnList = "trip_id"),
    @Index(name = "idx_res_passenger", columnList = "passenger_id"),
    @Index(name = "idx_res_driver", columnList = "driver_id"),
    @Index(name = "idx_res_status", columnList = "status")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @Column(name = "passenger_id", nullable = false)
    private Long passengerId;

    @Column(name = "passenger_name", nullable = false, length = 170)
    private String passengerName;

    // ── copie du trajet ──
    @Column(name = "driver_id", nullable = false)
    private Long driverId;

    @Column(name = "driver_name", nullable = false, length = 170)
    private String driverName;

    @Column(nullable = false, length = 120)
    private String origin;

    @Column(nullable = false, length = 120)
    private String destination;

    @Column(name = "departure_date", nullable = false)
    private LocalDate departureDate;

    @Column(name = "departure_time")
    private LocalTime departureTime;

    @Column(precision = 8, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ReservationStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    /** PAID, FREE (trajet gratuit) ou REFUNDED ; null tant que le conducteur n'a pas confirme */
    @Column(name = "payment_status", length = 20)
    private String paymentStatus;

    @Column(name = "invoice_number", length = 30)
    private String invoiceNumber;
}
