package aston_intensiv.notification_service.service;

import aston_intensiv.notification_service.event.Operation;
import aston_intensiv.notification_service.event.UserEvent;
import com.icegreen.greenmail.store.FolderException;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class EmailServiceNotificationTest {

    @Autowired
    private EmailService emailService;
    static GreenMail greenMail;

    @BeforeAll
    static void setUpGreenMail() {
        greenMail = new GreenMail(new ServerSetup(3025, null, "smtp"));
        greenMail.start();
    }

    @DynamicPropertySource
    static void mailProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> 3025);
    }

    @AfterEach
    void cleanMailBoxes() throws FolderException {
        greenMail.purgeEmailFromAllMailboxes();
    }

    @AfterAll
    static void tearDownGreenMail() {
        greenMail.stop();
    }

    @Test
    @DisplayName("EmailService: при событии CREATE отправляется письмо 'Аккаунт создан'")
    public void shouldSendCreateEmail_whenCreateEvent() throws Exception {
        UserEvent event = new UserEvent("test@mail.ru", Operation.CREATE);

        emailService.sendUserEvent(event);

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Аккаунт создан", messages[0].getSubject());
        String body = (String) messages[0].getContent();
        assertTrue(body.contains("успешно создан"));
    }

    @Test
    @DisplayName("EmailService: при событии DELETE отправляется письмо 'Аккаунт удалён'")
    public void shouldSendDeleteEmail_whenDeleteEvent() throws Exception {
        UserEvent event = new UserEvent("test@mail.ru", Operation.DELETE);

        emailService.sendUserEvent(event);

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Аккаунт удалён", messages[0].getSubject());
        String body = (String) messages[0].getContent();
        assertTrue(body.contains("был удалён"));
    }
}
