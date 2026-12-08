package tn.wasselni.user.mapper;

import tn.wasselni.user.dto.response.UserResponse;
import tn.wasselni.user.dto.response.VehicleResponse;
import tn.wasselni.user.model.User;
import tn.wasselni.user.model.Vehicle;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User u) {
        UserResponse r = new UserResponse();
        r.setId(u.getId());
        r.setFirstName(u.getFirstName());
        r.setLastName(u.getLastName());
        r.setEmail(u.getEmail());
        r.setPhone(u.getPhone());
        r.setBio(u.getBio());
        r.setAvatarUrl(u.getAvatarUrl());
        r.setHasVehicle(u.isHasVehicle());
        r.setVehicle(u.getVehicle() == null ? null : toResponse(u.getVehicle()));
        r.setRole(u.getRole());
        r.setCreatedAt(u.getCreatedAt());
        return r;
    }

    public static VehicleResponse toResponse(Vehicle v) {
        VehicleResponse r = new VehicleResponse();
        r.setId(v.getId());
        r.setBrand(v.getBrand());
        r.setModel(v.getModel());
        r.setColor(v.getColor());
        r.setLicensePlate(v.getLicensePlate());
        r.setSeats(v.getSeats());
        return r;
    }
}
