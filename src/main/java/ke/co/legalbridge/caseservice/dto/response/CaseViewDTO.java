package ke.co.legalbridge.caseservice.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record CaseViewDTO(
        String caseId,
        String email,
        String caseTypeName,
        String caseNumber,
        String title,
        String description,
        String urgencyLevel,
        BigDecimal budgetMin,
        BigDecimal budgetMax,
        String locationCity,
        String caseStatus,
        Boolean isRemoteOk,
        Boolean isAnonymous,
        LocalDateTime publishedOn
) {}
