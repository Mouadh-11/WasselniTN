package tn.wasselni.trip.controller;

import tn.wasselni.trip.dto.response.TripResponse;
import tn.wasselni.trip.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints reserves aux autres microservices (appeles par Booking via le reseau Docker).
 * Ils ne sont PAS routes par l'API Gateway, donc inaccessibles depuis l'exterieur.
 */
@RestController
@RequestMapping("/internal/trips")
@RequiredArgsConstructor
public class InternalTripController {

    private final TripService tripService;

    @PostMapping("/{id}/reserve-seat")
    public ResponseEntity<TripResponse> reserveSeat(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.reserveSeat(id));
    }

    @PostMapping("/{id}/release-seat")
    public ResponseEntity<TripResponse> releaseSeat(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.releaseSeat(id));
    }
}
