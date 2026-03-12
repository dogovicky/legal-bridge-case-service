package ke.co.legalbridge.caseservice.dto.request;

import java.util.UUID;

public record UpdateCaseStatusDTO(
        UUID clientId,
        String caseNumber,
        String status
) {}
