package tn.wasselni.notification.service;

import tn.wasselni.notification.model.NotificationDoc;
import tn.wasselni.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final MessageComposer composer;
    private final ChannelDispatcher dispatcher;

    public NotificationDoc send(long recipientUserId, String type, Map<String, String> data) {
        MessageComposer.Composed c = composer.compose(type, data);
        NotificationDoc saved = repository.save(NotificationDoc.builder()
            .recipientUserId(recipientUserId)
            .type(type)
            .title(c.title())
            .message(c.message())
            .data(data)
            .channels(c.channels())
            .createdAt(Instant.now())
            .read(false)
            .build());
        dispatcher.dispatch(saved);
        return saved;
    }

    public List<NotificationDoc> list(long userId, int limit) {
        int size = limit <= 0 ? 20 : Math.min(limit, 100);
        return repository.findByRecipientUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, size));
    }
}
