package tn.wasselni.trip.mapper;

import tn.wasselni.trip.dto.response.TripResponse;
import tn.wasselni.trip.model.Trip;

public final class TripMapper {

    private TripMapper() {
    }

    public static TripResponse toResponse(Trip t) {
        TripResponse r = new TripResponse();
        r.setId(t.getId());
        r.setOrigin(t.getOrigin());
        r.setDestination(t.getDestination());
        r.setDepartureDate(t.getDepartureDate());
        r.setDepartureTime(t.getDepartureTime());
        r.setSeatsAvailable(t.getSeatsAvailable());
        r.setSeatsTotal(t.getSeatsTotal());
        r.setPrice(t.getPrice());
        r.setDescription(t.getDescription());
        r.setStatus(t.getStatus());
        r.setDriverId(t.getDriverId());
        r.setDriverName(t.getDriverName());
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
