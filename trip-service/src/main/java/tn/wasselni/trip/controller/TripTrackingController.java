package tn.wasselni.trip.controller;

import tn.wasselni.trip.dto.request.PositionRequest;
import tn.wasselni.trip.dto.request.StartTripRequest;
import tn.wasselni.trip.dto.response.TrackingResponse;
import tn.wasselni.trip.security.AuthUser;
import tn.wasselni.trip.service.TripTrackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Suivi du trajet en cours. Le conducteur demarre, envoie sa position GPS et termine ;
 * toute personne connectee peut consulter l'etat (heure d'arrivee estimee, retard).
 */
@RestController
@RequestMapping("/api/trips/{id}")
@RequiredArgsConstructor
public class TripTrackingController {

    private final TripTrackingService trackingService;

    @PostMapping("/start")
    public ResponseEntity<TrackingResponse> start(@PathVariable Long id, AuthUser user,
                                                  @Valid @RequestBody(required = false) StartTripRequest request) {
        return ResponseEntity.ok(trackingService.start(id, user, request));
    }

    @PostMapping("/position")
    public ResponseEntity<TrackingResponse> position(@PathVariable Long id, AuthUser user,
                                                     @Valid @RequestBody PositionRequest request) {
        return ResponseEntity.ok(trackingService.sendPosition(id, user, request));
    }

    @GetMapping("/tracking")
    public ResponseEntity<TrackingResponse> tracking(@PathVariable Long id, AuthUser user) {
        return ResponseEntity.ok(trackingService.status(id));
    }

    @PostMapping("/finish")
    public ResponseEntity<Void> finish(@PathVariable Long id, AuthUser user) {
        trackingService.finish(id, user);
        return ResponseEntity.noContent().build();
    }
}
