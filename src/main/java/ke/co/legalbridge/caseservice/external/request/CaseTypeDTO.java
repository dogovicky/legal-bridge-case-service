package ke.co.legalbridge.caseservice.external.request;

import java.util.UUID;

public record CaseTypeDTO(
        UUID id,
        String name,
        String description
) {}
