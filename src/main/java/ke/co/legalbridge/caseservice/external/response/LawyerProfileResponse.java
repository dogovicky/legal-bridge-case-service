package ke.co.legalbridge.caseservice.external.response;

import java.util.UUID;

public record LawyerProfileResponse(
        UUID profileId,
        UUID userId,
        String firstName,
        String lastName,
        String phone,
        String barNumber
) {}
