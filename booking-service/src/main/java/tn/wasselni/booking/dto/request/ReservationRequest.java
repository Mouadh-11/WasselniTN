package tn.wasselni.booking.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReservationRequest {
    @NotNull(message = "L'identifiant du trajet est obligatoire")
    private Long tripId;
}
