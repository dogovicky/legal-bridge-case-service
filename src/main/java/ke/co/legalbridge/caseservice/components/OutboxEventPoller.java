package ke.co.legalbridge.caseservice.components;

import com.google.protobuf.util.JsonFormat;
import jakarta.transaction.Transactional;
import ke.co.legalbridge.caseservice.model.OutboxEvent;
import ke.co.legalbridge.caseservice.model.enums.OutboxStatus;
import ke.co.legalbridge.caseservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxEventPoller {

    private final OutboxEventRepository outboxEventRepo;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void pollAndPublish() {
        log.info("Polling for outbox events");
        List<OutboxEvent> pendingEvents = outboxEventRepo.findByStatus(OutboxStatus.PENDING);

        for (OutboxEvent event : pendingEvents) {
            try {

                rabbitTemplate.convertAndSend(
                        event.getExchange(),
                        event.getEventType(),
                        event.getPayload()
                );
                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                log.info("Published outbox event: {}", event.getEventType());
            } catch (Exception e) {
                event.setStatus(OutboxStatus.FAILED);
                log.error("Failed to publish event: {}, {}", e.getMessage(), event.getId());
            }
        }
    }

}
