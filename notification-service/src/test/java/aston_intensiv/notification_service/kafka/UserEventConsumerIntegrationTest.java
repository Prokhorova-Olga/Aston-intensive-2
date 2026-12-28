package aston_intensiv.notification_service.kafka;

import aston_intensiv.notification_service.event.Operation;
import aston_intensiv.notification_service.event.UserEvent;
import com.icegreen.greenmail.store.FolderException;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
public class UserEventConsumerIntegrationTest {

    static GreenMail greenMail;
    @Container
    static KafkaContainer kafkaContainer = new KafkaContainer(DockerImageName.parse("apache/kafka:3.7.0"));
    @Autowired
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @BeforeAll
    static void setUpGreenMail() {
        greenMail = new GreenMail(new ServerSetup(3025, null, "smtp"));
        greenMail.start();
    }

    @AfterAll
    static void tearDownGreenMail() {
        greenMail.stop();
    }

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
        registry.add("spring.kafka.producer.value-serializer",
                () -> "org.springframework.kafka.support.serializer.JacksonJsonSerializer");
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> 3025);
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

    @Test
    @DisplayName("Kafka user-events: при событии CREATE должен отправить письмо 'Аккаунт создан'")
    public void shouldSendCreateEmail_whenKafkaCreateEventReceived() throws Exception {
        UserEvent event = new UserEvent("test@mail.ru", Operation.CREATE);

        kafkaTemplate.send("user-events", event);

        assertTrue(greenMail.waitForIncomingEmail(10000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Аккаунт создан", messages[0].getSubject());
        String body = (String) messages[0].getContent();
        assertTrue(body.contains("успешно создан"));
    }

    @Test
    @DisplayName("Kafka user-events: при событии DELETE должен отправить письмо 'Аккаунт удалён'")
    public void shouldSendDeleteEmail_whenKafkaDeleteEventReceived() throws Exception {
        UserEvent event = new UserEvent("test@mail.ru", Operation.DELETE);

        kafkaTemplate.send("user-events", event);

        assertTrue(greenMail.waitForIncomingEmail(10000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Аккаунт удалён", messages[0].getSubject());
        String body = (String) messages[0].getContent();
        assertTrue(body.contains("был удалён"));
    }
}
