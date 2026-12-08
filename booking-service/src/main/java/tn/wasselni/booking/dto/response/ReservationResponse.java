package tn.wasselni.booking.dto.response;

import tn.wasselni.booking.model.ReservationStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class ReservationResponse {
    private Long id;
    private ReservationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime cancelledAt;

    // Trajet
    private Long tripId;
    private String origin;
    private String destination;
    private LocalDate departureDate;
    private LocalTime departureTime;
    private BigDecimal price;

    // Conducteur
    private Long driverId;
    private String driverName;

    // Passager
    private Long passengerId;
    private String passengerName;

    /** true si le depart est dans plus de 24h et la reservation pas deja annulee */
    private boolean canCancel;

    // Paiement (Payment Service)
    private String paymentStatus;
    private String invoiceNumber;
}
