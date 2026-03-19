package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.dto.client.HandleRequestDTO;
import ke.co.legalbridge.caseservice.exceptions.CaseNotFoundException;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import ke.co.legalbridge.caseservice.model.enums.HandleRequestStatus;
import ke.co.legalbridge.caseservice.repository.CaseHandleRequestRepository;
import ke.co.legalbridge.caseservice.repository.CaseRepository;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CaseHandlingService {

    /*
     * Client creates case
     * Recommendation engine returns lawyers
     * Client:
     * sends multiple requests at once (or selects a few)
     * Lawyers receive request (notify - elixir service)
     * First to accept → wins
     * System:
     * assigns case
     * cancels other requests
     */

    private final CaseRepository caseRepository;
    private final CaseHandleRequestRepository requestRepository;
    private final Clock clock;

    @Transactional
    public String sendHandleRequest(HandleRequestDTO handleRequestDTO) {
        // Verify Case ownership
        Case caseEntity = caseRepository.findById(handleRequestDTO.caseId())
                .orElseThrow(() -> new CaseNotFoundException("Case not found"));

        // Ownership check
        if (!caseEntity.getClientId().equals(handleRequestDTO.clientId())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED_ACCESS, "You do not own this case");
        }

        // Check if case is closed
        if (caseEntity.getCaseStatus() != CaseStatus.OPEN) {
            throw new BusinessException(ErrorCode.CASE_NOT_ACTIVE, "Case is not open for requests");
        }

        // Prevent duplicates
        if (requestRepository.existsByCaseEntity_IdAndTargetId(handleRequestDTO.caseId(), handleRequestDTO.targetId())) {
            return "Request already exists, please wait for the response";
        }

        LocalDateTime now = LocalDateTime.now(clock)
                .withNano(0);

        CaseHandleRequest handleRequest = CaseHandleRequest.builder()
                .caseEntity(caseEntity)
                .clientId(handleRequestDTO.clientId())
                .targetId(handleRequestDTO.targetId())
                .caseTypeId(handleRequestDTO.caseTypeId())
                .status(HandleRequestStatus.PENDING)
                .createdAt(now)
                .expiresAt(now.plusDays(7))
                .build();

        try {
            requestRepository.save(handleRequest);
        } catch (DataIntegrityViolationException e) {
            return "Request already exists, please wait for the response";
        }

        //TODO: Publish CaseHandleRequestCreatedEvent to Notification Service

        return "Request sent successfully";
    }

    // ============== HELPER METHODS ===============


}
