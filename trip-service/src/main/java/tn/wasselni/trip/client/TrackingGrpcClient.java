package tn.wasselni.trip.client;

import tn.wasselni.trip.exception.ResourceNotFoundException;
import tn.wasselni.trip.exception.ServiceUnavailableException;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.wasselni.grpc.tracking.PositionUpdate;
import tn.wasselni.grpc.tracking.StartTrackingRequest;
import tn.wasselni.grpc.tracking.TrackingServiceGrpc;
import tn.wasselni.grpc.tracking.TrackingStatus;
import tn.wasselni.grpc.tracking.TripRef;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** Client gRPC du Tracking Service (flux Trip -> Tracking de la fiche). */
@Slf4j
@Component
public class TrackingGrpcClient {

    private final ManagedChannel channel;
    private final TrackingServiceGrpc.TrackingServiceBlockingStub stub;

    public TrackingGrpcClient(@Value("${tracking.grpc.host}") String host,
                              @Value("${tracking.grpc.port}") int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        this.stub = TrackingServiceGrpc.newBlockingStub(channel);
    }

    public TrackingStatus start(StartTrackingRequest request) {
        return call(() -> stub().startTracking(request));
    }

    public TrackingStatus updatePosition(long tripId, double lat, double lng, double speedKmh) {
        PositionUpdate update = PositionUpdate.newBuilder()
            .setTripId(tripId).setLat(lat).setLng(lng).setSpeedKmh(speedKmh).build();
        return call(() -> stub().updatePosition(update));
    }

    public TrackingStatus status(long tripId) {
        return call(() -> stub().getStatus(TripRef.newBuilder().setTripId(tripId).build()));
    }

    public TrackingStatus stop(long tripId) {
        return call(() -> stub().stopTracking(TripRef.newBuilder().setTripId(tripId).build()));
    }

    private TrackingServiceGrpc.TrackingServiceBlockingStub stub() {
        return stub.withDeadlineAfter(5, TimeUnit.SECONDS);
    }

    private TrackingStatus call(Supplier<TrackingStatus> action) {
        try {
            return action.get();
        } catch (StatusRuntimeException e) {
            throw translate(e);
        }
    }

    private RuntimeException translate(StatusRuntimeException e) {
        String description = e.getStatus().getDescription() != null
            ? e.getStatus().getDescription() : "Erreur du Tracking Service";
        return switch (e.getStatus().getCode()) {
            case NOT_FOUND -> new ResourceNotFoundException(description);
            case FAILED_PRECONDITION -> new IllegalStateException(description);
            case INVALID_ARGUMENT -> new IllegalArgumentException(description);
            default -> {
                log.error("Tracking Service indisponible : {}", e.getStatus());
                yield new ServiceUnavailableException("Tracking Service indisponible");
            }
        };
    }

    @PreDestroy
    void close() {
        channel.shutdown();
    }
}
