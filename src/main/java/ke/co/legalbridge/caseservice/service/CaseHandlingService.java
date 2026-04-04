package ke.co.legalbridge.caseservice.service;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.util.JsonFormat;
import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestDTO;
import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestQueryDTO;
import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestResponseDTO;
import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestSummaryDTO;
import ke.co.legalbridge.caseservice.exceptions.CaseNotFoundException;
import ke.co.legalbridge.caseservice.exceptions.HandleRequestNotFound;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.model.CaseAssignment;
import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import ke.co.legalbridge.caseservice.model.OutboxEvent;
import ke.co.legalbridge.caseservice.model.enums.HandleRequestStatus;
import ke.co.legalbridge.caseservice.model.enums.OutboxStatus;
import ke.co.legalbridge.caseservice.repository.CaseHandleRequestRepository;
import ke.co.legalbridge.caseservice.repository.CaseRepository;
import ke.co.legalbridge.caseservice.repository.OutboxEventRepository;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.AuthSecurityException;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import ke.co.legalbridge.sharedlibraries.security.SecurityContextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ke.co.legalbridge.caseevents.CaseHandleRequestedEvent;
import ke.co.legalbridge.caseevents.CasePayload;
import ke.co.legalbridge.caseevents.CaseHandleRequestResponsedEvent;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class CaseHandlingService {
//
//    /*
//     * Client creates case
//     * Recommendation engine returns lawyers
//     * Client:
//     * sends multiple requests at once (or selects a few)
//     * Lawyers receive request (notify - elixir service)
//     * First to accept → wins
//     * System:
//     * assigns case
//     * cancels other requests
//     */
//
//    private final CaseRepository caseRepository;
//    private final CaseHandleRequestRepository requestRepository;
//    private final Clock clock;
//    private final CaseTypeService caseTypeService;
//    private final OutboxEventRepository outboxEventRepository;
//
//    @Transactional
//    public String sendHandleRequest(HandleRequestDTO handleRequestDTO) {
//        // Verify Case ownership
//        Case caseEntity = caseRepository.findById(handleRequestDTO.caseId())
//                .orElseThrow(() -> new CaseNotFoundException("Case not found"));
//
//        // Ownership check
//        if (!caseEntity.getClientId().equals(handleRequestDTO.clientId())) {
//            throw new BusinessException(ErrorCode.UNAUTHORIZED_ACCESS, "You do not own this case");
//        }
//
//        // Check if case is closed
//        if (caseEntity.getCaseStatus() != CaseStatus.OPEN) {
//            throw new BusinessException(ErrorCode.CASE_NOT_ACTIVE, "Case is not open for requests");
//        }
//
//        // Prevent duplicates
//        if (requestRepository.existsByCaseEntity_IdAndTargetId(handleRequestDTO.caseId(), handleRequestDTO.targetId())) {
//            return "Request already exists, please wait for the response";
//        }
//
//        LocalDateTime now = LocalDateTime.now(clock)
//                .withNano(0);
//
//        CaseHandleRequest handleRequest = CaseHandleRequest.builder()
//                .caseEntity(caseEntity)
//                .clientId(handleRequestDTO.clientId())
//                .targetId(handleRequestDTO.targetId())
//                .caseTypeId(handleRequestDTO.caseTypeId())
//                .status(HandleRequestStatus.PENDING)
//                .createdAt(now)
//                .expiresAt(now.plusDays(7))
//                .build();
//
//        try {
//            requestRepository.save(handleRequest);
//        } catch (DataIntegrityViolationException e) {
//            return "Request already exists, please wait for the response";
//        }
//
//        saveOutboxRequestEvent(handleRequest);
//
//        return "Request sent successfully";
//    }
//
//    @Transactional
//    public String returnHandleResponse(HandleRequestResponseDTO responseDTO) {
//
//        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
//
//        // Find Case and verify still open
//        Case caseEntity = caseRepository.findById(responseDTO.caseId())
//                .orElseThrow(() ->  new CaseNotFoundException("Case no longer exists"));
//
//        // Check if case is still open
//        if (caseEntity.getCaseStatus() != CaseStatus.OPEN) {
//            throw new BusinessException(ErrorCode.CASE_ALREADY_ASSIGNED, "Case already assigned");
//        }
//
//        // Verify request exists
//        CaseHandleRequest handleRequest = requestRepository.findByCaseEntity_IdAndTargetId(responseDTO.caseId(), responseDTO.targetId())
//                .orElseThrow(() -> new HandleRequestNotFound("Request not found"));
//
//        // Check request status (not canceled)
//        if (handleRequest.getStatus() != HandleRequestStatus.PENDING) {
//            throw new BusinessException(ErrorCode.CASE_ALREADY_ASSIGNED, "Case already assigned");
//        }
//
//        // Expiry check
//        if (handleRequest.getExpiresAt() != null && handleRequest.getExpiresAt().isBefore(now)) {
//            throw new BusinessException(ErrorCode.CONFLICT, "Request expired");
//        }
//
//        // Parse status safely
//        HandleRequestStatus status;
//        try {
//            status = HandleRequestStatus.valueOf(responseDTO.status());
//        } catch (IllegalArgumentException ex) {
//            throw new BusinessException(ErrorCode.INVALID_ENUM_VALUE, "Invalid status");
//        }
//
//        if (status == HandleRequestStatus.REJECTED) {
//            handleRequest.setStatus(HandleRequestStatus.REJECTED);
//            requestRepository.save(handleRequest);
//
//            log.info("Handle request rejected by target: {}", responseDTO.targetId());
//            return "Handle request rejected";
//        }
//
//        handleRequest.setStatus(HandleRequestStatus.ACCEPTED);
//        handleRequest.setExpiresAt(null);
//
//        // Update Case status
//        caseEntity.setCaseStatus(CaseStatus.ASSIGNED);
//        caseEntity.setUpdatedAt(now);
//
//        // Save the updates
//        requestRepository.save(handleRequest);
//        caseRepository.save(caseEntity);
//
//        // Cancel other requests
//        requestRepository.cancelOtherRequests(caseEntity.getId(), responseDTO.targetId());
//
//        /* ---- TODO ----------
//         * Publish event to Client
//         * return ResponseDTO with details
//         */
//        log.info("Handle request has been accepted: {}", responseDTO.targetId());
//        return "Handle request has been accepted by party: " + responseDTO.targetId();
//    }
//
//    // ============== HELPER METHODS ===============
//
//    private void saveOutboxRequestEvent(CaseHandleRequest handleRequest) {
//        try {
//            CaseHandleRequestedEvent event = buildRequestEvent(handleRequest);
//            String payloadJson = JsonFormat.printer().preservingProtoFieldNames().print(event);
//            outboxEventRepository.save(OutboxEvent.builder()
//                            .aggregateId(handleRequest.getId().toString())
//                            .aggregateType("Case Handling Request")
//                            .eventType("case.key")
//                            .exchange("legalbridge.notifications")
//                            .payload(payloadJson)
//                            .status(OutboxStatus.PENDING)
//                            .createdAt(Instant.now(clock))
//                    .build());
//        } catch (InvalidProtocolBufferException e) {
//            throw new BusinessException(ErrorCode.DATABASE_ERROR, e.getMessage());
//        }
//    }
//
////    private void saveOutboxResponseEvent(HandleRequestResponseDTO responseDTO) {
////        try {
////            CaseHandleRequestResponsedEvent event = buildResponseEvent(responseDTO);
////            String payloadJson = JsonFormat.printer().print(event);
////            outboxEventRepository.save(
////                    OutboxEvent.builder()
////                            .aggregateId(responseDTO.().toString())
////                            .aggregateType("Case Handling Request")
////                            .eventType("case.key")
////                            .exchange("legalbridge.notifications")
////                            .payload(payloadJson)
////                            .status(OutboxStatus.PENDING)
////                            .createdAt(Instant.now(clock))
////            );
////        }
////    }
//
//    private CaseHandleRequestedEvent buildRequestEvent(CaseHandleRequest handleRequest) {
//        // Find Case based on Handle Request infor
//        Case caseEntity = caseRepository.findById(handleRequest.getCaseEntity().getId())
//                .orElseThrow(() -> new CaseNotFoundException("Case not found"));
//        return CaseHandleRequestedEvent.newBuilder()
//                .setEventId(UUID.randomUUID().toString())
//                .setEventType("HandleRequestCreatedEvent")
//                .setSource("Case Handling Service")
//                .setPayload(
//                        CasePayload.newBuilder()
//                                .setCaseId(caseEntity.getId().toString())
//                                .setTitle(caseEntity.getTitle())
//                                .setDescription(caseEntity.getDescription())
//                                .setCaseType(caseTypeService.getCaseTypeName(handleRequest.getCaseTypeId()))
//                                .setCaseNumber(caseEntity.getCaseNumber())
//                                .setClientId(handleRequest.getClientId().toString())
//                                .setLawyerId(handleRequest.getTargetId().toString())
//                                .setStatus(caseEntity.getCaseStatus().toString())
//                                .setCity(caseEntity.getLocationCity())
//                                .build()
//                )
//                .build();
//    }
//
////    private CaseHandleRequestResponsedEvent buildResponseEvent(CaseHandleRequest handleRequest) {
////        // Find the hadle request.
////        CaseHandleRequest handleRequest = requestRepository.findByCaseEntity_Id()
////        Case caseEntity  = caseRepository.findById(handleRequest.())
////                .orElseThrow(() -> new CaseNotFoundException("Case not found"));
////        return CaseHandleRequestResponsedEvent.newBuilder()
////                .setSource("Case Handling Service")
////                .setEventId(UUID.randomUUID().toString())
////                .setEventType("HandleRequestResponsedEvent")
////                .setStatus(handleRequest.status())
////                .setPayload(
////                        CasePayload.newBuilder()
////                                .setCaseId(caseEntity.getId().toString())
////                                .setTitle(caseEntity.getTitle())
////                                .setDescription(caseEntity.getDescription())
////                                .setCaseType(caseTypeService.getCaseTypeName(handleRequest.caseTypeId()))
////                                .setCaseNumber(caseEntity.getCaseNumber())
////                                .setClientId(handleRequest.clientId().toString())
////                                .setLawyerId(handleRequest.targetId().toString())
////                                .setStatus(caseEntity.getCaseStatus().toString())
////                                .setCity(caseEntity.getLocationCity())
////                                .build()
////                )
////                .build();
////    }
//
//}

@Slf4j
@Service
@RequiredArgsConstructor
public class CaseHandlingService {

    private final CaseRepository caseRepository;
    private final CaseHandleRequestRepository requestRepository;
    private final Clock clock;
    private final CaseTypeService caseTypeService;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public String sendHandleRequest(HandleRequestDTO handleRequestDTO) {
        Case caseEntity = caseRepository.findById(handleRequestDTO.caseId())
                .orElseThrow(() -> new CaseNotFoundException("Case not found"));

        if (!caseEntity.getClientId().equals(handleRequestDTO.clientId())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED_ACCESS, "You do not own this case");
        }

        if (caseEntity.getCaseStatus() != CaseStatus.OPEN) {
            throw new BusinessException(ErrorCode.CASE_NOT_ACTIVE, "Case is not open for requests");
        }

        if (requestRepository.existsByCaseEntity_IdAndTargetId(handleRequestDTO.caseId(), handleRequestDTO.targetId())) {
            return "Request already exists, please wait for the response";
        }

        LocalDateTime now = LocalDateTime.now(clock).withNano(0);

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

        saveOutboxRequestEvent(handleRequest);
        return "Request sent successfully";
    }

    @Transactional
    public String returnHandleResponse(HandleRequestResponseDTO responseDTO) {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);

        Case caseEntity = caseRepository.findById(responseDTO.caseId())
                .orElseThrow(() -> new CaseNotFoundException("Case no longer exists"));

        if (caseEntity.getCaseStatus() != CaseStatus.OPEN) {
            throw new BusinessException(ErrorCode.CASE_ALREADY_ASSIGNED, "Case already assigned");
        }

        CaseHandleRequest handleRequest = requestRepository
                .findByCaseEntity_IdAndTargetId(responseDTO.caseId(), responseDTO.targetId())
                .orElseThrow(() -> new HandleRequestNotFound("Request not found"));

        if (handleRequest.getStatus() != HandleRequestStatus.PENDING) {
            throw new BusinessException(ErrorCode.CASE_ALREADY_ASSIGNED, "Case already assigned");
        }

        if (handleRequest.getExpiresAt() != null && handleRequest.getExpiresAt().isBefore(now)) {
            throw new BusinessException(ErrorCode.CONFLICT, "Request expired");
        }

        HandleRequestStatus status;
        try {
            status = HandleRequestStatus.valueOf(responseDTO.status());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.INVALID_ENUM_VALUE, "Invalid status");
        }

        if (status == HandleRequestStatus.REJECTED) {
            handleRequest.setStatus(HandleRequestStatus.REJECTED);
            requestRepository.save(handleRequest);
            saveOutboxResponseEvent(handleRequest, caseEntity, HandleRequestStatus.REJECTED);  // <-- publish rejection
            log.info("Handle request rejected by target: {}", responseDTO.targetId());
            return "Handle request rejected";
        }

        handleRequest.setStatus(HandleRequestStatus.ACCEPTED);
        handleRequest.setExpiresAt(null);

        caseEntity.setCaseStatus(CaseStatus.ASSIGNED);
        caseEntity.setUpdatedAt(now);

        requestRepository.save(handleRequest);
        caseRepository.save(caseEntity);

        requestRepository.cancelOtherRequests(caseEntity.getId(), responseDTO.targetId());

        saveOutboxResponseEvent(handleRequest, caseEntity, HandleRequestStatus.ACCEPTED);  // <-- publish acceptance
        log.info("Handle request accepted by party: {}", responseDTO.targetId());
        return "Handle request has been accepted by party: " + responseDTO.targetId();
    }

    public List<HandleRequestSummaryDTO> getHandleRequestsForCase(HandleRequestQueryDTO queryDTO) {
        UUID clientId = getCurrentUserId();
        Case caseEntity = caseRepository.findById(queryDTO.caseId())
                .orElseThrow(() -> new CaseNotFoundException("Case not found"));

        if (!caseEntity.getClientId().equals(clientId)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED_ACCESS, "You do not own this case");
        }

        return requestRepository.findAllByCaseIdAndClientId(queryDTO.caseId(), clientId)
                .stream()
                .map(r -> new HandleRequestSummaryDTO(
                        r.getId(),
                        r.getTargetId(),
                        r.getStatus(),
                        r.getCreatedAt(),
                        r.getExpiresAt()
                ))
                .toList();
    }

    // ============== HELPER METHODS ===============

    private void saveOutboxRequestEvent(CaseHandleRequest handleRequest) {
        try {
            CaseHandleRequestedEvent event = buildRequestEvent(handleRequest);
            String payloadJson = JsonFormat.printer().preservingProtoFieldNames().print(event);
            outboxEventRepository.save(OutboxEvent.builder()
                    .aggregateId(handleRequest.getId().toString())
                    .aggregateType("CaseHandleRequest")
                    .eventType("case.handle_request.created")
                    .exchange("legalbridge.notifications")
                    .payload(payloadJson)
                    .status(OutboxStatus.PENDING)
                    .createdAt(Instant.now(clock))
                    .build());
        } catch (InvalidProtocolBufferException e) {
            throw new BusinessException(ErrorCode.DATABASE_ERROR, e.getMessage());
        }
    }

    private void saveOutboxResponseEvent(CaseHandleRequest handleRequest, Case caseEntity, HandleRequestStatus responseStatus) {
        try {
            CaseHandleRequestResponsedEvent event = buildResponseEvent(handleRequest, caseEntity, responseStatus);
            String payloadJson = JsonFormat.printer().preservingProtoFieldNames().print(event);
            outboxEventRepository.save(OutboxEvent.builder()
                    .aggregateId(handleRequest.getId().toString())
                    .aggregateType("CaseHandleRequest")
                    .eventType("case.handle_request.responded")
                    .exchange("legalbridge.notifications")
                    .payload(payloadJson)
                    .status(OutboxStatus.PENDING)
                    .createdAt(Instant.now(clock))
                    .build());
        } catch (InvalidProtocolBufferException e) {
            throw new BusinessException(ErrorCode.DATABASE_ERROR, e.getMessage());
        }
    }

    private CaseHandleRequestedEvent buildRequestEvent(CaseHandleRequest handleRequest) {
        Case caseEntity = caseRepository.findById(handleRequest.getCaseEntity().getId())
                .orElseThrow(() -> new CaseNotFoundException("Case not found"));

        return CaseHandleRequestedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CaseHandleRequestCreatedEvent")
                .setSource("CaseHandlingService")
                .setPayload(buildCasePayload(handleRequest, caseEntity))
                .build();
    }

    private CaseHandleRequestResponsedEvent buildResponseEvent(CaseHandleRequest handleRequest, Case caseEntity, HandleRequestStatus responseStatus) {
        return CaseHandleRequestResponsedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CaseHandleRequestRespondedEvent")
                .setSource("CaseHandlingService")
                .setStatus(responseStatus.name())
                .setPayload(buildCasePayload(handleRequest, caseEntity))
                .build();
    }

    private CasePayload buildCasePayload(CaseHandleRequest handleRequest, Case caseEntity) {
        return CasePayload.newBuilder()
                .setCaseId(caseEntity.getId().toString())
                .setTitle(caseEntity.getTitle())
                .setDescription(caseEntity.getDescription())
                .setCaseType(caseTypeService.getCaseTypeName(handleRequest.getCaseTypeId()))
                .setCaseNumber(caseEntity.getCaseNumber())
                .setClientId(handleRequest.getClientId().toString())
                .setLawyerId(handleRequest.getTargetId().toString())
                .setStatus(caseEntity.getCaseStatus().toString())
                .setCity(caseEntity.getLocationCity())
                .build();
    }

    private UUID getCurrentUserId() {
        String userId = SecurityContextUtil.getCurrentUserId();
        if (userId == null) {
            throw AuthSecurityException.unauthorized("Case Handling Service");
        }
        return UUID.fromString(userId);
    }
}
