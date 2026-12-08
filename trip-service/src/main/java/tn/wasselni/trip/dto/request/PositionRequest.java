package tn.wasselni.trip.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PositionRequest {
    @NotNull @DecimalMin("-90") @DecimalMax("90") private Double lat;
    @NotNull @DecimalMin("-180") @DecimalMax("180") private Double lng;
    /** Vitesse en km/h (facultatif) */
    @DecimalMin("0") private Double speedKmh;
}
