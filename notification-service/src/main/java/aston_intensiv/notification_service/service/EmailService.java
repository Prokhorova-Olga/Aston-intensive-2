package aston_intensiv.notification_service.service;

import aston_intensiv.notification_service.event.UserEvent;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendUserEvent(UserEvent event) {
        String subject;
        String text;
        switch (event.getOperation()) {
            case CREATE -> {
                subject = "Аккаунт создан";
                text = "Здравствуйте! Ваш аккаунт на сайте был успешно создан.";
            }
            case DELETE -> {
                subject = "Аккаунт удалён";
                text = "Здравствуйте! Ваш аккаунт был удалён.";
            }
            default ->
                    throw new IllegalArgumentException("Некорректный ввод данных, повторите попытку." + event.getOperation());
        }
        sendEmail(event.getEmail(), subject, text);
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(to);
        mailMessage.setSubject(subject);
        mailMessage.setText(text);
        mailSender.send(mailMessage);
    }
}
