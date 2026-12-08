package tn.wasselni.user.controller;

import tn.wasselni.user.dto.request.UpdateProfileRequest;
import tn.wasselni.user.dto.request.VehicleRequest;
import tn.wasselni.user.dto.response.UserResponse;
import tn.wasselni.user.security.AuthUser;
import tn.wasselni.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(
        AuthUser user,
        @RequestPart(value = "data", required = false) UpdateProfileRequest request,
        @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        return ResponseEntity.ok(userService.updateProfile(user, request, avatar));
    }

    @PutMapping("/me/vehicle")
    public ResponseEntity<UserResponse> updateVehicle(AuthUser user, @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(userService.updateVehicle(user, request));
    }
}
