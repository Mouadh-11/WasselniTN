package tn.wasselni.user.service;

import tn.wasselni.user.dto.request.UpdateProfileRequest;
import tn.wasselni.user.dto.request.VehicleRequest;
import tn.wasselni.user.dto.response.UserResponse;
import tn.wasselni.user.exception.ResourceNotFoundException;
import tn.wasselni.user.mapper.UserMapper;
import tn.wasselni.user.model.User;
import tn.wasselni.user.model.Vehicle;
import tn.wasselni.user.repository.UserRepository;
import tn.wasselni.user.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return UserMapper.toResponse(findById(id));
    }

    @Transactional
    public UserResponse updateProfile(AuthUser authUser, UpdateProfileRequest request, MultipartFile avatar) {
        User user = findById(authUser.id());
        if (request != null) {
            if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
            if (request.getLastName() != null) user.setLastName(request.getLastName());
            if (request.getPhone() != null) user.setPhone(request.getPhone());
            if (request.getBio() != null) user.setBio(request.getBio());
        }
        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatarUrl("/uploads/" + saveAvatar(avatar));
        }
        return UserMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateVehicle(AuthUser authUser, VehicleRequest request) {
        User user = findById(authUser.id());
        Vehicle vehicle = user.getVehicle() != null ? user.getVehicle() : new Vehicle();
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setColor(request.getColor());
        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setSeats(request.getSeats());
        vehicle.setUser(user);
        user.setVehicle(vehicle);
        user.setHasVehicle(true);
        return UserMapper.toResponse(userRepository.save(user));
    }

    private User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur " + id + " introuvable"));
    }

    private String saveAvatar(MultipartFile file) {
        try {
            String filename = UUID.randomUUID() + "." + extensionOf(file.getOriginalFilename());
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(filename).toAbsolutePath());
            return filename;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'enregistrer l'avatar : " + e.getMessage());
        }
    }

    private String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) return "jpg";
        String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        return ext.matches("[a-z0-9]{1,5}") ? ext : "jpg";
    }
}
