package ke.co.legalbridge.caseservice.utils;

import ke.co.legalbridge.caseservice.BaseIntegrationTest;
import ke.co.legalbridge.caseservice.repository.CaseNumberSequenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;


@Transactional
public class CaseNumberGenerationIntegrationTest extends BaseIntegrationTest {

    @Autowired private CaseNumberGenerator caseNumberGenerator;
    @Autowired private CaseNumberSequenceRepository sequenceRepository;

    @Test
    void shouldIncrementSequenceOnEachCall() {
        String first  = caseNumberGenerator.generate(LocalDateTime.of(2026, 12, 1, 0, 0));
        String second = caseNumberGenerator.generate(LocalDateTime.of(2026, 12, 1, 0, 0));
        String third  = caseNumberGenerator.generate(LocalDateTime.of(2026, 12, 1, 0, 0));

        assertThat(first).isEqualTo("CASE-L0012026");
        assertThat(second).isEqualTo("CASE-L0022026");
        assertThat(third).isEqualTo("CASE-L0032026");
    }

    @Test
    void shouldResetCounterAcrossMonths() {
        String march = caseNumberGenerator.generate(LocalDateTime.of(2026, 3, 1, 0, 0));
        String april = caseNumberGenerator.generate(LocalDateTime.of(2026, 4, 1, 0, 0));

        assertThat(march).isEqualTo("CASE-C0012026");
        assertThat(april).isEqualTo("CASE-D0012026"); // resets to 001
    }

    @Test
    void shouldHandleConcurrentGenerationWithoutDuplicates() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<String> results = ConcurrentHashMap.newKeySet();

        CountDownLatch latch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                results.add(caseNumberGenerator.generate(LocalDateTime.of(2026, 5, 1, 0, 0)));
                latch.countDown();
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();
        assertThat(results).hasSize(threadCount); //no duplicates
    }

}
