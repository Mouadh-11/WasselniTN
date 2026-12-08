package tn.wasselni.trip.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/** Tous les champs sont optionnels si la ville d'arrivee est connue (voir CityCoordinates). */
@Data
public class StartTripRequest {
    @DecimalMin("-90") @DecimalMax("90") private Double destinationLat;
    @DecimalMin("-180") @DecimalMax("180") private Double destinationLng;
    @Min(1) @Max(1440) private Integer estimatedDurationMinutes;
}
