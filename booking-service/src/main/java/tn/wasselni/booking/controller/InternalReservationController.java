package tn.wasselni.booking.controller;

import tn.wasselni.booking.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoint reserve aux autres microservices (Trip -> Booking). Non route par la Gateway.
 */
@RestController
@RequestMapping("/internal/reservations")
@RequiredArgsConstructor
public class InternalReservationController {

    private final ReservationService reservationService;

    @GetMapping("/trip/{tripId}/passengers")
    public ResponseEntity<List<Long>> confirmedPassengers(@PathVariable Long tripId) {
        return ResponseEntity.ok(reservationService.getConfirmedPassengerIds(tripId));
    }
}
