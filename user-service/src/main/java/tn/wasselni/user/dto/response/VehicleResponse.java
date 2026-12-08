package tn.wasselni.user.dto.response;

import lombok.Data;

@Data
public class VehicleResponse {
    private Long id;
    private String brand;
    private String model;
    private String color;
    private String licensePlate;
    private Integer seats;
}
