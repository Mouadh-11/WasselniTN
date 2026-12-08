package tn.wasselni.trip.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Coordonnees GPS (lat, lng) des principales villes tunisiennes, pour estimer la duree d'un trajet. */
public final class CityCoordinates {

    private static final Map<String, double[]> CITIES = Map.ofEntries(
        Map.entry("tunis", new double[]{36.8065, 10.1815}),
        Map.entry("ariana", new double[]{36.8665, 10.1647}),
        Map.entry("ben arous", new double[]{36.7531, 10.2189}),
        Map.entry("manouba", new double[]{36.8081, 10.0863}),
        Map.entry("bizerte", new double[]{37.2744, 9.8739}),
        Map.entry("nabeul", new double[]{36.4513, 10.7357}),
        Map.entry("hammamet", new double[]{36.4000, 10.6167}),
        Map.entry("zaghouan", new double[]{36.4029, 10.1429}),
        Map.entry("beja", new double[]{36.7256, 9.1817}),
        Map.entry("jendouba", new double[]{36.5011, 8.7802}),
        Map.entry("le kef", new double[]{36.1826, 8.7148}),
        Map.entry("kef", new double[]{36.1826, 8.7148}),
        Map.entry("siliana", new double[]{36.0849, 9.3708}),
        Map.entry("sousse", new double[]{35.8256, 10.6369}),
        Map.entry("monastir", new double[]{35.7643, 10.8113}),
        Map.entry("mahdia", new double[]{35.5047, 11.0622}),
        Map.entry("kairouan", new double[]{35.6781, 10.0963}),
        Map.entry("kasserine", new double[]{35.1676, 8.8365}),
        Map.entry("sidi bouzid", new double[]{35.0382, 9.4849}),
        Map.entry("sfax", new double[]{34.7406, 10.7603}),
        Map.entry("gafsa", new double[]{34.4250, 8.7842}),
        Map.entry("gabes", new double[]{33.8815, 10.0982}),
        Map.entry("medenine", new double[]{33.3549, 10.5055}),
        Map.entry("djerba", new double[]{33.8076, 10.8451}),
        Map.entry("houmt souk", new double[]{33.8758, 10.8575}),
        Map.entry("tataouine", new double[]{32.9297, 10.4518}),
        Map.entry("tozeur", new double[]{33.9197, 8.1335}),
        Map.entry("kebili", new double[]{33.7044, 8.9690})
    );

    private CityCoordinates() {
    }

    public static Optional<double[]> find(String city) {
        if (city == null) {
            return Optional.empty();
        }
        String key = Normalizer.normalize(city, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .trim();
        return Optional.ofNullable(CITIES.get(key));
    }

    /** Distance a vol d'oiseau en km (haversine). */
    public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
