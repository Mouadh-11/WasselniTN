package tn.wasselni.booking.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class WaitingListResponse {
    private Long id;
    private Integer position;
    private LocalDateTime joinedAt;

    private Long tripId;
    private String origin;
    private String destination;
    private LocalDate departureDate;
    private LocalTime departureTime;
    private String driverName;
}
