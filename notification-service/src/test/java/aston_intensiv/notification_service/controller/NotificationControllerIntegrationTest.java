package aston_intensiv.notification_service.controller;

import aston_intensiv.notification_service.dto.NotificationRequest;
import aston_intensiv.notification_service.event.Operation;
import com.icegreen.greenmail.store.FolderException;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class NotificationControllerIntegrationTest {

    static GreenMail greenMail;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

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

    @AfterAll
    static void tearDownGreenMail() {
        greenMail.stop();
    }

    @AfterEach
    void cleanMailBoxes() throws FolderException {
        greenMail.purgeEmailFromAllMailboxes();
    }

    @Test
    @DisplayName("POST /api/notifications/send:: при событии CREATE отправляется письмо 'Аккаунт создан' ")
    public void shouldSendCreateEmail_whenPostNotificationRequestWithCreate() throws Exception {
        NotificationRequest request = new NotificationRequest("test@mail.ru", Operation.CREATE);
        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/notifications/send").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk());

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Аккаунт создан", messages[0].getSubject());
        String body = (String) messages[0].getContent();
        assertTrue(body.contains("успешно создан"));
    }

    @Test
    @DisplayName("POST /api/notifications/send:: при событии DELETE отправляется письмо 'Аккаунт удалён' ")
    public void shouldSendDeleteEmail_whenPostNotificationRequestWithDelete() throws Exception {
        NotificationRequest request = new NotificationRequest("test@mail.ru", Operation.DELETE);
        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/notifications/send").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk());

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Аккаунт удалён", messages[0].getSubject());
        String body = (String) messages[0].getContent();
        assertTrue(body.contains("был удалён"));
    }
}
