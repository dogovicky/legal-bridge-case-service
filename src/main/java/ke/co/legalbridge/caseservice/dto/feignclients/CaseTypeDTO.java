package ke.co.legalbridge.caseservice.dto.feignclients;

import java.util.UUID;

public record CaseTypeDTO(
        UUID id,
        String name,
        String description
) {}
