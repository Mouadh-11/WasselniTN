package tn.wasselni.booking.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Vue du trajet telle que renvoyee par le Trip Service (seuls les champs utiles ici). */
public record TripView(
    Long id,
    String origin,
    String destination,
    LocalDate departureDate,
    LocalTime departureTime,
    Integer seatsAvailable,
    BigDecimal price,
    String status,
    Long driverId,
    String driverName
) {
}
