package tn.wasselni.notification.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notifications")
public class NotificationDoc {

    @Id
    private String id;

    @Indexed
    private Long recipientUserId;

    private String type;
    private String title;
    private String message;
    private Map<String, String> data;
    /** EMAIL, SMS, PUSH */
    private List<String> channels;
    private Instant createdAt;
    private boolean read;
}
