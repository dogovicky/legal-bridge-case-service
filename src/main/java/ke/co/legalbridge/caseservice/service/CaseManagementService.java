package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.dto.request.CreateCaseDTO;
import ke.co.legalbridge.caseservice.dto.response.CaseViewDTO;
import ke.co.legalbridge.caseservice.mappers.CaseMapper;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.repository.CaseRepository;
import ke.co.legalbridge.caseservice.utils.CaseNumberGenerator;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.enums.UrgencyLevel;
import ke.co.legalbridge.sharedlibraries.exceptions.AuthSecurityException;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import ke.co.legalbridge.sharedlibraries.security.SecurityContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CaseManagementService {
    /*
     * Case Creation Overall Flow
     * 1. Client creates a Case and adds the required details, the Case is set to "OPEN" by default
     * 2. Upload Case Documents (optional)
     * 3. After Step 1, publish CaseCreatedEvent to Recommendation Engine and Matchmaking Engine
     * 4. Return best possible Lawyers depending on Clients case details
     * 5. User can request a lawyer from the list, or search their own preferred Lawyer.
     * 6. After choosing Lawyer, publish CaseMatchedEvent to Notify lawyer
     * 7. If Lawyer accepts after negotiations, publish CaseAssignedEvent to update Case Details (set Status)
     * 8. Regular updates on hearings, requirments etc.
     * 9. After successful completion, client will close case, closed cases will be saved for audit purposes
     */

    private final CaseMapper caseMapper;
    private final CaseRepository caseRepository;
    private final CaseNumberGenerator caseNumberGenerator;

    private final String SERVICE_NAME = "Create-Case-Service";

    // Case creation service
    @Transactional
    public String createCase(CreateCaseDTO caseDTO) {
        // Get Client id
        UUID clientId = getCurrentUserId();

        // Create a unique case number
        String caseNumber = caseNumberGenerator.generate(LocalDateTime.now());

        // Create the case
        Case clientCase = caseMapper.createCaseDtoToCase(caseDTO);
        clientCase.setClientId(clientId);
        clientCase.setCaseNumber(caseNumber);
        clientCase.setUrgencyLevel(UrgencyLevel.valueOf(caseDTO.urgencyLevel()));
        clientCase.setCreatedAt(LocalDateTime.now());
        clientCase.setUpdatedAt(LocalDateTime.now());
        clientCase.setCaseStatus(CaseStatus.OPEN);
        caseRepository.save(clientCase);

        // TODO: Publish CaseCreatedEvent to recommendation and match making engines
        return "Case created successfully, we'll find you the best possible Lawyers or LawFirm's to handle your Case.";
    }

    // Update Case details
    public void updateCaseDetails() {

    }

    // View Case details
    public CaseViewDTO viewCaseDetails(String caseNumber) {
        // Any role can view case details

        // Fetch case using case number
        Case caseEntity = caseRepository.findByCaseNumber(caseNumber)
                .orElseThrow(() -> new BusinessException(ErrorCode.CASE_NOT_FOUND, "Case not found"));

        // If Case exists, fetch owner details and case type name, fetch details via API

        // Create case view
        CaseViewDTO caseViewDTO = caseMapper.createCaseViewFronCase(caseEntity);
        return caseViewDTO;
    }

    // ================== HELPER METHODS ===============
    private UUID getCurrentUserId() {
        String userId = SecurityContextUtil.getCurrentUserId();
        if (userId == null) {
            throw AuthSecurityException.unauthorized(SERVICE_NAME);
        }
        return UUID.fromString(userId);
    }

}
