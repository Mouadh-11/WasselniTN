package tn.wasselni.trip.dto.response;

import tn.wasselni.trip.model.TripStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class TripResponse {
    private Long id;
    private String origin;
    private String destination;
    private LocalDate departureDate;
    private LocalTime departureTime;
    private Integer seatsAvailable;
    private Integer seatsTotal;
    private BigDecimal price;
    private String description;
    private TripStatus status;
    private Long driverId;
    private String driverName;
    private LocalDateTime createdAt;
}
