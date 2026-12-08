package tn.wasselni.trip.model;

public enum TripStatus {
    ACTIVE,        // ouvert aux reservations
    FULL,          // complet
    IN_PROGRESS,   // le conducteur a demarre le trajet (suivi GPS actif)
    CANCELLED,
    COMPLETED
}
