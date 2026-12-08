package tn.wasselni.trip.dto.response;

import lombok.Data;

@Data
public class TrackingResponse {
    private Long tripId;
    private boolean active;
    private double lat;
    private double lng;
    private double distanceRemainingKm;
    /** Heure d'arrivee estimee (ISO-8601, UTC) */
    private String eta;
    /** Heure d'arrivee prevue au depart (ISO-8601, UTC) */
    private String plannedArrival;
    private long delayMinutes;
    private boolean delayed;
    private long lastUpdateEpoch;
}
