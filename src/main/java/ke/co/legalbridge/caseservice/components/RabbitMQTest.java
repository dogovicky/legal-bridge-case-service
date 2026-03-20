package ke.co.legalbridge.caseservice.components;

import ke.co.legalbridge.caseservice.model.OutboxEvent;
import ke.co.legalbridge.caseservice.model.enums.OutboxStatus;
import ke.co.legalbridge.caseservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("dev")
public class RabbitMQTest implements CommandLineRunner {

    private final OutboxEventRepository eventRepository;

//    @EventListener(ApplicationReadyEvent.class)
    @Override
    public void run(String... args) throws Exception {
        log.info("=========== Testing RabbitMQ Connection ===============");
        String email = "dogovicky05@gmail.com";
        byte[] payload = email.getBytes(StandardCharsets.UTF_8);
        
        try {
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateId(UUID.randomUUID().toString())
                    .aggregateType("Case Created")
                    .eventType("CaseCreatedEvent")
                    .exchange("x.case-created")
                    .publishedAt(instant())
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(instant())
                    .build();
            eventRepository.save(outboxEvent);
            log.info("Outbox Event Published: {}", outboxEvent);
        } catch (Exception ex) {
            log.error("Failed to publish event", ex);
        }
        
    }
    
    private Instant instant() {
        Clock clock = Clock.systemUTC();
        return Instant.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

}
