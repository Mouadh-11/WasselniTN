package tn.wasselni.user.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class VehicleRequest {
    @NotBlank private String brand;
    @NotBlank private String model;
    @NotBlank private String color;
    private String licensePlate;
    @NotNull @Min(1) @Max(9) private Integer seats;
}
