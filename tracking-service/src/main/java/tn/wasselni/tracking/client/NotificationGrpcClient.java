package tn.wasselni.tracking.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.wasselni.grpc.notification.NotificationServiceGrpc;
import tn.wasselni.grpc.notification.SendNotificationRequest;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Flux Tracking -> Notification (gRPC) : alertes de retard. */
@Slf4j
@Component
public class NotificationGrpcClient {

    private final ManagedChannel channel;
    private final NotificationServiceGrpc.NotificationServiceBlockingStub stub;

    public NotificationGrpcClient(@Value("${notification.grpc.host}") String host,
                                  @Value("${notification.grpc.port}") int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        this.stub = NotificationServiceGrpc.newBlockingStub(channel);
    }

    /** Une notification ne doit jamais faire echouer le suivi : on log seulement l'erreur. */
    public void send(long userId, String type, Map<String, String> data) {
        try {
            stub.withDeadlineAfter(3, TimeUnit.SECONDS).sendNotification(
                SendNotificationRequest.newBuilder()
                    .setRecipientUserId(userId)
                    .setType(type)
                    .putAllData(data)
                    .build());
        } catch (StatusRuntimeException e) {
            log.warn("Notification {} non envoyee a l'utilisateur {} : {}", type, userId, e.getStatus());
        }
    }

    @PreDestroy
    void close() {
        channel.shutdown();
    }
}
