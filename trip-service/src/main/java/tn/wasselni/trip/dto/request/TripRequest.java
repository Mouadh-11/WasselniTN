package tn.wasselni.trip.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TripRequest {
    @NotBlank private String origin;
    @NotBlank private String destination;
    @NotNull @FutureOrPresent private LocalDate departureDate;
    private LocalTime departureTime;
    @NotNull @Min(1) @Max(8) private Integer seatsAvailable;
    @DecimalMin("0.0") private BigDecimal price;
    @Size(max = 1000) private String description;
}
