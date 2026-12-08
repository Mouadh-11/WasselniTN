package tn.wasselni.user.service;

import tn.wasselni.user.dto.request.LoginRequest;
import tn.wasselni.user.dto.request.RegisterRequest;
import tn.wasselni.user.dto.response.JwtResponse;
import tn.wasselni.user.dto.response.UserResponse;
import tn.wasselni.user.exception.InvalidCredentialsException;
import tn.wasselni.user.exception.ResourceNotFoundException;
import tn.wasselni.user.mapper.UserMapper;
import tn.wasselni.user.model.Role;
import tn.wasselni.user.model.User;
import tn.wasselni.user.repository.UserRepository;
import tn.wasselni.user.security.AuthUser;
import tn.wasselni.user.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public JwtResponse register(RegisterRequest request) {
        String email = request.getEmail().toLowerCase().trim();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("Un compte avec cet email existe déjà");
        }
        User user = User.builder()
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .email(email)
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .phone(request.getPhone())
            .role(Role.USER)
            .hasVehicle(false)
            .build();
        User saved = userRepository.save(user);
        log.info("Utilisateur inscrit : id={}", saved.getId());
        return new JwtResponse(jwtService.generateToken(saved), UserMapper.toResponse(saved));
    }

    @Transactional(readOnly = true)
    public JwtResponse login(LoginRequest request) {
        String email = request.getEmail().toLowerCase().trim();
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new InvalidCredentialsException("Email ou mot de passe invalide"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Email ou mot de passe invalide");
        }
        return new JwtResponse(jwtService.generateToken(user), UserMapper.toResponse(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(AuthUser authUser) {
        User user = userRepository.findById(authUser.id())
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        return UserMapper.toResponse(user);
    }
}
