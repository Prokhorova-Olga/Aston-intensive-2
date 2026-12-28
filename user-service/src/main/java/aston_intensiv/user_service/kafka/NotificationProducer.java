package aston_intensiv.user_service.kafka;

import aston_intensiv.user_service.event.Operation;
import aston_intensiv.user_service.event.UserEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationProducer {

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    public NotificationProducer(KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(String email, Operation operation) {
        UserEvent event = new UserEvent(email, operation);
        kafkaTemplate.send("user-events", event);
    }
}
