package tn.wasselni.notification.grpc;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Demarre le serveur gRPC avec tous les services (BindableService) presents dans le contexte Spring. */
@Slf4j
@Component
public class GrpcServerLifecycle implements SmartLifecycle {

    private final List<BindableService> services;
    private final int port;
    private Server server;
    private volatile boolean running;

    public GrpcServerLifecycle(List<BindableService> services, @Value("${grpc.server.port}") int port) {
        this.services = services;
        this.port = port;
    }

    @Override
    public void start() {
        try {
            ServerBuilder<?> builder = ServerBuilder.forPort(port);
            services.forEach(builder::addService);
            server = builder.build().start();
            running = true;
            log.info("Serveur gRPC demarre sur le port {}", port);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de demarrer le serveur gRPC sur le port " + port, e);
        }
        // Thread non-daemon : garde la JVM en vie (ce service n'a pas de serveur web)
        Thread keepAlive = new Thread(() -> {
            try {
                server.awaitTermination();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "grpc-keep-alive");
        keepAlive.setDaemon(false);
        keepAlive.start();
    }

    @Override
    public void stop() {
        running = false;
        if (server != null) {
            server.shutdown();
            try {
                server.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
