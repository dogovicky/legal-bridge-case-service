package ke.co.legalbridge.caseservice.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateCaseDTO(
        UUID caseTypeId,
        String title,
        String description,
        String urgencyLevel,
        BigDecimal budgetMin,
        BigDecimal budgetMax,
        String preferredLanguage,
        String locationCity,
        Boolean isRemoteOk,
        Boolean isAnonymous
) {}
