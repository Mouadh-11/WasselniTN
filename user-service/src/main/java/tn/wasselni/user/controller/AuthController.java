package tn.wasselni.user.controller;

import tn.wasselni.user.dto.request.LoginRequest;
import tn.wasselni.user.dto.request.RegisterRequest;
import tn.wasselni.user.dto.response.JwtResponse;
import tn.wasselni.user.dto.response.UserResponse;
import tn.wasselni.user.security.AuthUser;
import tn.wasselni.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<JwtResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(AuthUser user) {
        return ResponseEntity.ok(authService.getCurrentUser(user));
    }
}
