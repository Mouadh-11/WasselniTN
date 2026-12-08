package tn.wasselni.user.dto.response;

import tn.wasselni.user.model.Role;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String bio;
    private String avatarUrl;
    private boolean hasVehicle;
    private VehicleResponse vehicle;
    private Role role;
    private LocalDateTime createdAt;
}
