package tn.wasselni.tracking.grpc;

import tn.wasselni.tracking.model.TrackingState;
import tn.wasselni.tracking.service.TrackingService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.wasselni.grpc.tracking.PositionUpdate;
import tn.wasselni.grpc.tracking.StartTrackingRequest;
import tn.wasselni.grpc.tracking.TrackingServiceGrpc;
import tn.wasselni.grpc.tracking.TrackingStatus;
import tn.wasselni.grpc.tracking.TripRef;

import java.util.NoSuchElementException;
import java.util.function.Supplier;

/** Implementation du contrat tracking.proto. */
@Slf4j
@Component
@RequiredArgsConstructor
public class TrackingGrpcService extends TrackingServiceGrpc.TrackingServiceImplBase {

    private final TrackingService trackingService;

    @Override
    public void startTracking(StartTrackingRequest request, StreamObserver<TrackingStatus> observer) {
        handle(observer, () -> trackingService.start(request));
    }

    @Override
    public void updatePosition(PositionUpdate request, StreamObserver<TrackingStatus> observer) {
        handle(observer, () -> trackingService.updatePosition(request));
    }

    @Override
    public void getStatus(TripRef request, StreamObserver<TrackingStatus> observer) {
        handle(observer, () -> trackingService.status(request.getTripId()));
    }

    @Override
    public void stopTracking(TripRef request, StreamObserver<TrackingStatus> observer) {
        handle(observer, () -> trackingService.stop(request.getTripId()));
    }

    private void handle(StreamObserver<TrackingStatus> observer, Supplier<TrackingState> action) {
        try {
            observer.onNext(toProto(action.get()));
            observer.onCompleted();
        } catch (NoSuchElementException e) {
            observer.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            observer.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalStateException e) {
            observer.onError(Status.FAILED_PRECONDITION.withDescription(e.getMessage()).asRuntimeException());
        } catch (RuntimeException e) {
            log.error("Erreur interne de suivi", e);
            observer.onError(Status.INTERNAL.withDescription("Erreur interne").asRuntimeException());
        }
    }

    private TrackingStatus toProto(TrackingState s) {
        return TrackingStatus.newBuilder()
            .setTripId(s.getTripId())
            .setActive(s.isActive())
            .setLat(s.getLat())
            .setLng(s.getLng())
            .setDistanceRemainingKm(s.getDistanceRemainingKm())
            .setEtaEpoch(s.getEtaEpoch())
            .setPlannedArrivalEpoch(s.getPlannedArrivalEpoch())
            .setDelayMinutes(s.getDelayMinutes())
            .setDelayed(s.getDelayMinutes() > 0)
            .setLastUpdateEpoch(s.getLastUpdateEpoch())
            .build();
    }
}
