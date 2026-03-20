package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestDTO;
import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestResponseDTO;
import ke.co.legalbridge.caseservice.exceptions.CaseNotFoundException;
import ke.co.legalbridge.caseservice.exceptions.HandleRequestNotFound;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.model.CaseAssignment;
import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import ke.co.legalbridge.caseservice.model.enums.HandleRequestStatus;
import ke.co.legalbridge.caseservice.repository.CaseHandleRequestRepository;
import ke.co.legalbridge.caseservice.repository.CaseRepository;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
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

    @Transactional
    public String returnHandleResponse(HandleRequestResponseDTO responseDTO) {

        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);

        // Find Case and verify still open
        Case caseEntity = caseRepository.findById(responseDTO.caseId())
                .orElseThrow(() ->  new CaseNotFoundException("Case no longer exists"));

        // Check if case is still open
        if (caseEntity.getCaseStatus() != CaseStatus.OPEN) {
            throw new BusinessException(ErrorCode.CASE_ALREADY_ASSIGNED, "Case already assigned");
        }

        // Verify request exists
        CaseHandleRequest handleRequest = requestRepository.findByCaseEntity_IdAndTargetId(responseDTO.caseId(), responseDTO.targetId())
                .orElseThrow(() -> new HandleRequestNotFound("Request not found"));

        // Check request status (not cancelled)
        if (handleRequest.getStatus() != HandleRequestStatus.PENDING) {
            throw new BusinessException(ErrorCode.CASE_ALREADY_ASSIGNED, "Case already assigned");
        }

        // Expiry check
        if (handleRequest.getExpiresAt() != null && handleRequest.getExpiresAt().isBefore(now)) {
            throw new BusinessException(ErrorCode.CONFLICT, "Request expired");
        }

        // Parse status safely
        HandleRequestStatus status;
        try {
            status = HandleRequestStatus.valueOf(responseDTO.status());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.INVALID_ENUM_VALUE, "Invalid status");
        }

        if (status == HandleRequestStatus.REJECTED) {
            handleRequest.setStatus(HandleRequestStatus.REJECTED);
            requestRepository.save(handleRequest);

            log.info("Handle request rejected by target: {}", responseDTO.targetId());
            return "Handle request rejected";
        }

        handleRequest.setStatus(HandleRequestStatus.ACCEPTED);
        handleRequest.setExpiresAt(null);

        // Update Case status
        caseEntity.setCaseStatus(CaseStatus.ASSIGNED);
        caseEntity.setUpdatedAt(now);

        // Save the updates
        requestRepository.save(handleRequest);
        caseRepository.save(caseEntity);

        // Cancel other requests
        requestRepository.cancelOtherRequests(caseEntity.getId(), responseDTO.targetId());

        /* ---- TODO ----------
         * Publish event to Client
         * return ResponseDTO with details
         */
        log.info("Handle request has been accepted: {}", responseDTO.targetId());
        return "Handle request has been accepted by party: " + responseDTO.targetId();
    }

    // ============== HELPER METHODS ===============

}
