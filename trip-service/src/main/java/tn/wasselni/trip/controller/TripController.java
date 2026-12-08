package tn.wasselni.trip.controller;

import tn.wasselni.trip.dto.request.TripRequest;
import tn.wasselni.trip.dto.request.TripStatusRequest;
import tn.wasselni.trip.dto.response.TripResponse;
import tn.wasselni.trip.model.TripStatus;
import tn.wasselni.trip.security.AuthUser;
import tn.wasselni.trip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @GetMapping
    public ResponseEntity<Page<TripResponse>> getAll(
        @RequestParam(required = false) String origin,
        @RequestParam(required = false) String destination,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam(required = false) Integer minSeats,
        @RequestParam(required = false) TripStatus status,
        @PageableDefault(size = 12, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(tripService.findAll(origin, destination, date, minSeats, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.getById(id));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<TripResponse>> byDriver(@PathVariable Long driverId) {
        return ResponseEntity.ok(tripService.getByDriver(driverId));
    }

    @PostMapping
    public ResponseEntity<TripResponse> create(AuthUser user, @Valid @RequestBody TripRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tripService.create(user, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TripResponse> update(@PathVariable Long id, AuthUser user,
                                               @Valid @RequestBody TripRequest request) {
        return ResponseEntity.ok(tripService.update(id, user, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, AuthUser user) {
        tripService.delete(id, user);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TripResponse> changeStatus(@PathVariable Long id, AuthUser user,
                                                     @Valid @RequestBody TripStatusRequest request) {
        return ResponseEntity.ok(tripService.changeStatus(id, user, request));
    }
}
