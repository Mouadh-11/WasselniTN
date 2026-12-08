package tn.wasselni.notification.grpc;

import tn.wasselni.notification.model.NotificationDoc;
import tn.wasselni.notification.service.NotificationService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.wasselni.grpc.notification.ListNotificationsRequest;
import tn.wasselni.grpc.notification.ListNotificationsResponse;
import tn.wasselni.grpc.notification.NotificationItem;
import tn.wasselni.grpc.notification.NotificationServiceGrpc;
import tn.wasselni.grpc.notification.SendNotificationRequest;
import tn.wasselni.grpc.notification.SendNotificationResponse;

/** Implementation du contrat notification.proto. */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationGrpcService extends NotificationServiceGrpc.NotificationServiceImplBase {

    private final NotificationService notificationService;

    @Override
    public void sendNotification(SendNotificationRequest request, StreamObserver<SendNotificationResponse> observer) {
        if (request.getRecipientUserId() <= 0 || request.getType().isBlank()) {
            observer.onError(Status.INVALID_ARGUMENT
                .withDescription("recipient_user_id et type sont obligatoires").asRuntimeException());
            return;
        }
        try {
            NotificationDoc saved = notificationService.send(
                request.getRecipientUserId(), request.getType(), request.getDataMap());
            observer.onNext(SendNotificationResponse.newBuilder()
                .setNotificationId(saved.getId()).setAccepted(true).build());
            observer.onCompleted();
        } catch (RuntimeException e) {
            log.error("Echec d'enregistrement de la notification", e);
            observer.onError(Status.INTERNAL.withDescription("Erreur interne").asRuntimeException());
        }
    }

    @Override
    public void listNotifications(ListNotificationsRequest request, StreamObserver<ListNotificationsResponse> observer) {
        try {
            ListNotificationsResponse.Builder response = ListNotificationsResponse.newBuilder();
            for (NotificationDoc n : notificationService.list(request.getUserId(), request.getLimit())) {
                response.addItems(NotificationItem.newBuilder()
                    .setId(n.getId())
                    .setType(n.getType())
                    .setTitle(n.getTitle())
                    .setMessage(n.getMessage())
                    .addAllChannels(n.getChannels())
                    .setCreatedAtEpoch(n.getCreatedAt().getEpochSecond())
                    .build());
            }
            observer.onNext(response.build());
            observer.onCompleted();
        } catch (RuntimeException e) {
            log.error("Echec de lecture des notifications", e);
            observer.onError(Status.INTERNAL.withDescription("Erreur interne").asRuntimeException());
        }
    }
}
