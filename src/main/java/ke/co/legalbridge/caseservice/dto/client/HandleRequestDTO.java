package ke.co.legalbridge.caseservice.dto.client;

import java.util.UUID;

public record HandleRequestDTO(
        UUID caseId,
        UUID clientId,
        UUID targetId,
        UUID caseTypeId
) {}
