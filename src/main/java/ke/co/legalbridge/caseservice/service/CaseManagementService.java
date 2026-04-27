package ke.co.legalbridge.caseservice.service;

import com.google.protobuf.util.JsonFormat;
import ke.co.legalbridge.caseservice.dto.request.CreateCaseDTO;
import ke.co.legalbridge.caseservice.dto.request.DeleteCaseRequestDTO;
import ke.co.legalbridge.caseservice.dto.request.UpdateCaseStatusDTO;
import ke.co.legalbridge.caseservice.dto.response.CaseViewDTO;
import ke.co.legalbridge.caseservice.enumerations.CaseErrorCode;
import ke.co.legalbridge.caseservice.exceptions.CaseAlreadyClosedException;
import ke.co.legalbridge.caseservice.exceptions.CaseNotFoundException;
import ke.co.legalbridge.caseservice.mappers.CaseMapper;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.model.OutboxEvent;
import ke.co.legalbridge.caseservice.model.enums.OutboxStatus;
import ke.co.legalbridge.caseservice.repository.CaseRepository;
import ke.co.legalbridge.caseservice.repository.OutboxEventRepository;
import ke.co.legalbridge.caseservice.utils.CaseNumberGenerator;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.enums.UrgencyLevel;
import ke.co.legalbridge.sharedlibraries.exceptions.AuthSecurityException;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import ke.co.legalbridge.sharedlibraries.security.SecurityContextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ke.co.legalbridge.caseevents.CaseCreatedEvent;
import ke.co.legalbridge.caseevents.CasePayload;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CaseManagementService {
    /*
     * Case Creation Overall Flow
     * 1. Client creates a Case and adds the required details, the Case is s
     * 2. Upload Case Documents (optional)
     * 3. After Step 1, publish CaseCreatedEvent to Recommendation Engine and Matchmaking Engine
     * 4. Return best possible Lawyers depeimport ke.co.legalbridge.caseevents.CaseCreatedEvent;
     * 5. User can request a lawyer from the list, or search their own preferred Lawyer.
     * 6. After choosing Lawyer, publish CaseMatchedEvent to Notify lawyer
     * 7. If Lawyer accepts after negotiations, publish CaseAssignedEvent to update Case Details (set Status)
     * 8. Regular updates on hearings, requirments etc.
     * 9. After successful completion, client will close case, closed cases will be saved for audit purposes
     */

    private final CaseMapper caseMapper;
    private final CaseRepository caseRepository;
    private final CaseNumberGenerator caseNumberGenerator;
    private final CaseTypeService caseTypeService;
    private final OutboxEventRepository eventRepository;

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

        saveOutboxEvent(clientCase);
        return "Case created successfully, we'll find you the best possible Lawyers or LawFirm's to handle your Case.";
    }

    // Update Case details
    public void updateCaseDetails() {

    }

    // Delete Case
    @Transactional
    public String deleteCaseByCaseNumber(DeleteCaseRequestDTO requestDTO) {

        UUID clientId = getCurrentUserId();

        // Validate case ownership and authentication
        Case caseEntity = caseRepository.findByCaseNumberAndClientId(requestDTO.caseNumber(), clientId)
                .orElseThrow(() -> CaseNotFoundException.caseNotFound(requestDTO.caseNumber(), SERVICE_NAME));

        // Check if case is still in progress, must be closed first before deleting
        if (caseEntity.getCaseStatus() == CaseStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.CONFLICT, "Case still in progress. Please close before deletion.", SERVICE_NAME);
        }

        // Delete case
        caseRepository.delete(caseEntity);

        // TODO: Publish CaseDeletedEvent for notification sending

        return "Case deleted successfully";
    }

    // View Case details
    public CaseViewDTO viewCaseDetails(String caseNumber) {
        // Fetch case using case number
        Case caseEntity = caseRepository.findByCaseNumber(caseNumber)
                .orElseThrow(() -> new BusinessException(ErrorCode.CASE_NOT_FOUND, "Case not found"));

        return buildCaseView(caseEntity);
    }

    // Update case status
    @Transactional
    public CaseViewDTO updateCaseStatus(UpdateCaseStatusDTO caseStatusDTO) {
        // Verify ownership: Find case by CaseNumber and ClientId
        Case caseEntity = caseRepository.findByCaseNumberAndClientId(caseStatusDTO.caseNumber(), caseStatusDTO.clientId())
                .orElseThrow(() -> new CaseNotFoundException("Case not found"));

        // Check current case status (should not be closed)
        if (caseEntity.getCaseStatus().equals(CaseStatus.CLOSED)) {
            throw new CaseAlreadyClosedException("Case has been closed");
        }

        // Update case status depending on user's requirement
        caseEntity.setCaseStatus(CaseStatus.valueOf(caseStatusDTO.status()));
        caseRepository.save(caseEntity);
        return buildCaseView(caseEntity);
    }

    // ================ List client cases =============
    public List<CaseViewDTO> clientCases() {
        UUID userId = getCurrentUserId();
        List<CaseViewDTO> caseViewDTOList = new ArrayList<>();

        List<Case> cases = caseRepository.findAllByClientId(userId);
        if (cases == null) {
            return new ArrayList<>();
        }

        for (Case caseEntity : cases) {
            CaseViewDTO caseViewDTO = buildCaseView(caseEntity);
            caseViewDTOList.add(caseViewDTO);
        }
        return caseViewDTOList;
    }

    // ================== HELPER METHODS ===============
    private UUID getCurrentUserId() {
        String userId = SecurityContextUtil.getCurrentUserId();
        if (userId == null) {
            throw AuthSecurityException.unauthorized(SERVICE_NAME);
        }
        return UUID.fromString(userId);
    }

    private CaseViewDTO buildCaseView(Case caseEntity) {
        String email = getClientsEmail(caseEntity.getClientId());
        String caseTypeName = getCaseTypeName(caseEntity.getCaseTypeId());
        String caseId = caseEntity.getId().toString();
        CaseViewDTO caseViewDTO = caseMapper.createCaseViewFromCase(caseEntity);
        return new CaseViewDTO(
                caseId,
                email,                        // from userClient
                caseTypeName,                   // from caseTypeCache
                caseViewDTO.caseNumber(),
                caseViewDTO.title(),
                caseViewDTO.description(),
                caseViewDTO.urgencyLevel(),
                caseViewDTO.budgetMin(),
                caseViewDTO.budgetMax(),
                caseViewDTO.locationCity(),
                caseViewDTO.caseStatus(),
                caseViewDTO.isRemoteOk(),
                caseViewDTO.isAnonymous(),
                caseViewDTO.publishedOn()
        );
    }

    private String getCaseTypeName(UUID caseTypeId) {
        return caseTypeService.getCaseTypeName(caseTypeId);
    }

    private String getClientsEmail(UUID clientId) {
        // TODO: Implement feign client to fetch user's email if not anonymous
        return null;
    }

    // ========== Save outbox events ===============
    private void saveOutboxEvent(Case caseEntity) {
        try {
            CaseCreatedEvent event = buildCaseCreatedEvent(caseEntity);
            String payload = JsonFormat.printer().preservingProtoFieldNames().print(event);
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateId(UUID.randomUUID().toString())
                    .aggregateType("Case Created")
                    .eventType("CaseCreatedEvent")
                    .exchange("x.case-created")
                    .publishedAt(instant())
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(instant())
                    .build();
            eventRepository.save(outboxEvent);
            log.info("Outbox Event Published: {}", outboxEvent);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.DATABASE_ERROR, e.getMessage());
        }
    }

    private CaseCreatedEvent buildCaseCreatedEvent(Case caseEntity) {
        return CaseCreatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CaseCreatedEvent")
                .setSource(SERVICE_NAME)
                .setPayload(
                        CasePayload.newBuilder()
                                .setCaseId(caseEntity.getId().toString())
                                .setTitle(caseEntity.getTitle())
                                .setDescription(caseEntity.getDescription())
                                .setCaseNumber(caseEntity.getCaseNumber())
                                .setClientId(caseEntity.getClientId().toString())
                                .setStatus(caseEntity.getCaseStatus().toString())
                                .setCity(caseEntity.getLocationCity())
                                .build()
                )
                .build();
    }

    private Instant instant() {
        Clock clock = Clock.systemUTC();
        return Instant.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

}
