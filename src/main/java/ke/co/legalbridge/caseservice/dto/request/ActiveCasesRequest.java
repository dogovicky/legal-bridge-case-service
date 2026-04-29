package ke.co.legalbridge.caseservice.dto.request;

import java.util.UUID;

public record ActiveCasesRequest(
        UUID lawyerProfileId
) {}
