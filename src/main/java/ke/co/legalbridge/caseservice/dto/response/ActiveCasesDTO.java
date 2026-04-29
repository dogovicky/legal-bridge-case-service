package ke.co.legalbridge.caseservice.dto.response;

public record ActiveCasesDTO(
        String clientId,
        String lawyerId,
        String status,
        CaseViewDTO caseDetails
) {}
