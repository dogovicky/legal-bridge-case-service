package ke.co.legalbridge.caseservice.external.response;

import java.util.UUID;

public record ClientProfileResponse(
        UUID id, // profile id
        UUID userId,
        String firstName,
        String lastName,
        String phone,
        String gender
) {}
