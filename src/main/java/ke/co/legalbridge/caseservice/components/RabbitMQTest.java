package ke.co.legalbridge.caseservice.components;

import ke.co.legalbridge.caseservice.model.OutboxEvent;
import ke.co.legalbridge.caseservice.model.enums.OutboxStatus;
import ke.co.legalbridge.caseservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import ke.co.legalbridge.caseevents.CaseCreatedEvent;
import ke.co.legalbridge.caseevents.CasePayload;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("dev")
public class RabbitMQTest implements CommandLineRunner {

    private final OutboxEventRepository eventRepository;

    @Override
    @NullMarked
    public void run(String... args) {
        log.info("=========== Testing RabbitMQ Connection ===============");
        CaseCreatedEvent event = CaseCreatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CaseCreatedEvent")
                .setSource("case-service")
                .setPayload(
                        CasePayload.newBuilder()
                                .setCaseId(UUID.randomUUID().toString())
                                .setTitle("Test Case")
                                .setDescription("Testing CaseCreatedEvent publishing")
                                .setCaseNumber("CASE-001B2026")
                                .setClientId(UUID.randomUUID().toString())
                                .setStatus("OPEN")
                                .build()
                )
                .build();
//        String email = "dogovicky05@gmail.com";
//        byte[] payload = event.getBytes(StandardCharsets.UTF_8);
        
        try {
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateId(UUID.randomUUID().toString())
                    .aggregateType("Case Created")
                    .eventType("CaseCreatedEvent")
                    .exchange("x.case-created")
                    .publishedAt(instant())
                    .payload(event.toByteArray())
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
