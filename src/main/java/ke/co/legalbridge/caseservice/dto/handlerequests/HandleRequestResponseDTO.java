package ke.co.legalbridge.caseservice.dto.handlerequests;

import java.util.UUID;

public record HandleRequestResponseDTO(
        UUID caseId,
        UUID clientId,
        UUID targetId,
        String status,
        UUID caseTypeId
) {}
