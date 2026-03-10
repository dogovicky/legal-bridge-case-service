package ke.co.legalbridge.caseservice.utils;

/*
 * Utility class for generating unique case numbers
 * Format: CASE-C0012026
 */

import ke.co.legalbridge.caseservice.repository.CaseNumberSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class CaseNumberGenerator {

    private static final String[] MONTH_CODES =
            {"A","B","C","D","E","F","G","H","I","J","K","L"};

    private final CaseNumberSequenceRepository sequenceRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String generate(LocalDateTime createdAt) {
        String monthCode = MONTH_CODES[createdAt.getMonthValue() - 1];
        int year = createdAt.getYear();
        String key = monthCode + "-" + year;

        int next = sequenceRepository.incrementAndGet(key);
        return String.format("CASE-%s%03d%d", monthCode, next, year);
    }

}
