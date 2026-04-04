package ke.co.legalbridge.caseservice.dto.handlerequests;

import ke.co.legalbridge.caseservice.model.enums.HandleRequestStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record HandleRequestSummaryDTO(
        UUID requestId,
        UUID targetId,
        HandleRequestStatus status,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {}
