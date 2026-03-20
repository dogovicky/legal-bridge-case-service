package ke.co.legalbridge.caseservice.dto.handlerequests;

import java.util.UUID;

public record HandleRequestDTO(
        UUID caseId,
        UUID clientId,
        UUID targetId,
        UUID caseTypeId
) {}
