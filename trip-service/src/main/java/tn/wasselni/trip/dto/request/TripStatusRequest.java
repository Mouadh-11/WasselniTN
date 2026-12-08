package tn.wasselni.trip.dto.request;

import tn.wasselni.trip.model.TripStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TripStatusRequest {
    @NotNull private TripStatus status;
}
