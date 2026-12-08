package tn.wasselni.booking.client;

import tn.wasselni.booking.model.NotifType;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.wasselni.grpc.notification.NotificationServiceGrpc;
import tn.wasselni.grpc.notification.SendNotificationRequest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Flux Booking -> Notification (gRPC). Une notification qui echoue ne doit jamais faire
 * echouer une reservation : l'erreur est seulement loguee.
 */
@Slf4j
@Component
public class GrpcNotificationAdapter implements NotificationPort {

    private final ManagedChannel channel;
    private final NotificationServiceGrpc.NotificationServiceBlockingStub stub;

    public GrpcNotificationAdapter(@Value("${notification.grpc.host}") String host,
                                   @Value("${notification.grpc.port}") int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        this.stub = NotificationServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public void notify(Long recipientUserId, NotifType type, Map<String, Object> payload) {
        Map<String, String> data = new LinkedHashMap<>();
        payload.forEach((k, v) -> data.put(k, String.valueOf(v)));
        try {
            stub.withDeadlineAfter(3, TimeUnit.SECONDS).sendNotification(
                SendNotificationRequest.newBuilder()
                    .setRecipientUserId(recipientUserId)
                    .setType(type.name())
                    .putAllData(data)
                    .build());
        } catch (StatusRuntimeException e) {
            log.warn("Notification {} non envoyee a l'utilisateur {} : {}", type, recipientUserId, e.getStatus());
        }
    }

    @PreDestroy
    void close() {
        channel.shutdown();
    }
}
