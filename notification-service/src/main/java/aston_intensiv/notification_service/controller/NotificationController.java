package aston_intensiv.notification_service.controller;

import aston_intensiv.notification_service.dto.NotificationRequest;
import aston_intensiv.notification_service.event.UserEvent;
import aston_intensiv.notification_service.service.EmailService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public void sendNotification(@RequestBody NotificationRequest request) {
        UserEvent event = new UserEvent(request.getEmail(), request.getOperation());
        emailService.sendUserEvent(event);
    }
}
