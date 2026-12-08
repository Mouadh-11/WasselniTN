package tn.wasselni.tracking.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Etat d'un suivi de trajet, stocke dans un hash Redis (tracking:trip:{id}). */
@Data
public class TrackingState {

    private long tripId;
    private boolean active;
    private long driverId;
    private String origin = "";
    private String destination = "";
    private double destLat;
    private double destLng;
    private long plannedArrivalEpoch;
    private List<Long> passengerIds = new ArrayList<>();

    private boolean hasPosition;
    private double lat;
    private double lng;
    private double speedKmh;
    private double distanceRemainingKm;
    private long etaEpoch;
    private long delayMinutes;
    /** Retard (min) au moment de la derniere alerte envoyee, 0 si aucune */
    private long lastAlertDelay;
    private long lastUpdateEpoch;

    public Map<String, String> toMap() {
        Map<String, String> m = new HashMap<>();
        m.put("tripId", String.valueOf(tripId));
        m.put("active", String.valueOf(active));
        m.put("driverId", String.valueOf(driverId));
        m.put("origin", origin);
        m.put("destination", destination);
        m.put("destLat", String.valueOf(destLat));
        m.put("destLng", String.valueOf(destLng));
        m.put("plannedArrivalEpoch", String.valueOf(plannedArrivalEpoch));
        m.put("passengerIds", passengerIds.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse(""));
        m.put("hasPosition", String.valueOf(hasPosition));
        m.put("lat", String.valueOf(lat));
        m.put("lng", String.valueOf(lng));
        m.put("speedKmh", String.valueOf(speedKmh));
        m.put("distanceRemainingKm", String.valueOf(distanceRemainingKm));
        m.put("etaEpoch", String.valueOf(etaEpoch));
        m.put("delayMinutes", String.valueOf(delayMinutes));
        m.put("lastAlertDelay", String.valueOf(lastAlertDelay));
        m.put("lastUpdateEpoch", String.valueOf(lastUpdateEpoch));
        return m;
    }

    public static Optional<TrackingState> fromMap(Map<Object, Object> m) {
        if (m == null || m.isEmpty()) {
            return Optional.empty();
        }
        TrackingState s = new TrackingState();
        s.tripId = Long.parseLong(get(m, "tripId", "0"));
        s.active = Boolean.parseBoolean(get(m, "active", "false"));
        s.driverId = Long.parseLong(get(m, "driverId", "0"));
        s.origin = get(m, "origin", "");
        s.destination = get(m, "destination", "");
        s.destLat = Double.parseDouble(get(m, "destLat", "0"));
        s.destLng = Double.parseDouble(get(m, "destLng", "0"));
        s.plannedArrivalEpoch = Long.parseLong(get(m, "plannedArrivalEpoch", "0"));
        String ids = get(m, "passengerIds", "");
        if (!ids.isBlank()) {
            for (String id : ids.split(",")) {
                s.passengerIds.add(Long.parseLong(id.trim()));
            }
        }
        s.hasPosition = Boolean.parseBoolean(get(m, "hasPosition", "false"));
        s.lat = Double.parseDouble(get(m, "lat", "0"));
        s.lng = Double.parseDouble(get(m, "lng", "0"));
        s.speedKmh = Double.parseDouble(get(m, "speedKmh", "0"));
        s.distanceRemainingKm = Double.parseDouble(get(m, "distanceRemainingKm", "0"));
        s.etaEpoch = Long.parseLong(get(m, "etaEpoch", "0"));
        s.delayMinutes = Long.parseLong(get(m, "delayMinutes", "0"));
        s.lastAlertDelay = Long.parseLong(get(m, "lastAlertDelay", "0"));
        s.lastUpdateEpoch = Long.parseLong(get(m, "lastUpdateEpoch", "0"));
        return Optional.of(s);
    }

    private static String get(Map<Object, Object> m, String key, String def) {
        Object v = m.get(key);
        return v == null ? def : v.toString();
    }
}
