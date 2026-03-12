package ke.co.legalbridge.caseservice.utils;

/*
 * Utility class for generating unique case numbers
 * Format: CASE-C0012026
 */

import ke.co.legalbridge.caseservice.model.CaseNumberSequence;
import ke.co.legalbridge.caseservice.repository.CaseNumberSequenceRepository;
import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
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

        int maxRetries = 5;
        for (int attempt = 0; attempt < maxRetries; attempt++) {
            try {
                CaseNumberSequence sequence = sequenceRepository.findByIdForUpdate(key)
                        .map(s -> {
                            s.setLastCount(s.getLastCount() + 1);
                            return s;
                        }).orElse(new CaseNumberSequence(key, 1));

                sequenceRepository.saveAndFlush(sequence);
                return String.format("CASE-%s%03d%d", monthCode, sequence.getLastCount(), year);

            } catch (ObjectOptimisticLockingFailureException ex) {
                log.warn("Optimistic lock conflic on attempt {}, retrying...", attempt);
                if (attempt == maxRetries - 1) {
                    throw new BusinessException(ErrorCode.CONFLICT,
                            "Failed to generate Case Number after " + maxRetries + " attempts");
                }
            }
        }
        throw new BusinessException(ErrorCode.DATABASE_ERROR, "Unreachable");
    }

}
