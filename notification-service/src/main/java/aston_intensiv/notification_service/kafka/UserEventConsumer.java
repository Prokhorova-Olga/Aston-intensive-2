package aston_intensiv.notification_service.kafka;

import aston_intensiv.notification_service.event.UserEvent;
import aston_intensiv.notification_service.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventConsumer {

    private final EmailService emailService;

    public UserEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void consume(UserEvent event) {
        emailService.sendUserEvent(event);
    }
}
