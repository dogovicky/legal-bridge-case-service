package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.dto.request.ActiveCasesRequest;
import ke.co.legalbridge.caseservice.dto.response.ActiveCasesDTO;
import ke.co.legalbridge.caseservice.dto.response.CaseViewDTO;
import ke.co.legalbridge.caseservice.external.clients.LawyerFeignClient;
import ke.co.legalbridge.caseservice.external.response.LawyerProfileResponse;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import ke.co.legalbridge.caseservice.repository.CaseHandleRequestRepository;
import ke.co.legalbridge.sharedlibraries.exceptions.AuthSecurityException;
import ke.co.legalbridge.sharedlibraries.security.SecurityContextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaseWorkspaceService {

    private final CaseTypeService caseTypeService;
    private final CaseHandleRequestRepository handleRequestRepository;
    private final LawyerFeignClient lawyerFeignClient;

    public List<ActiveCasesDTO> getActiveCases() {

        UUID lawyerUserId = getCurrentUserId();

        LawyerProfileResponse lawyerProfile = lawyerFeignClient.getLawyerProfileByUserId(lawyerUserId);

        log.info("================ User ID: {} ===============", lawyerUserId);
        log.info("================ Profile ID: {} ==============", lawyerProfile.id());

        // Find all accepted case requests
        List<CaseHandleRequest> accepted = handleRequestRepository.findAcceptedCasesByLawyer(lawyerProfile.id());

        return accepted.stream()
                .map(this::mapToActiveCases)
                .toList();

    }

    private ActiveCasesDTO mapToActiveCases(CaseHandleRequest request) {
        Case caseEntity = request.getCaseEntity();

        String caseTypeName = getCaseTypeName(caseEntity.getCaseTypeId());

        CaseViewDTO caseViewDTO = CaseViewDTO.builder()
                .caseId(caseEntity.getId().toString())
                .caseTypeName(caseTypeName)
                .caseNumber(caseEntity.getCaseNumber())
                .title(caseEntity.getTitle())
                .description(caseEntity.getDescription())
                .urgencyLevel(caseEntity.getUrgencyLevel().name())
                .budgetMin(caseEntity.getBudgetMin())
                .budgetMax(caseEntity.getBudgetMax())
                .locationCity(caseEntity.getLocationCity())
                .caseStatus(caseEntity.getCaseStatus().name())
                .isRemoteOk(caseEntity.getIsRemoteOk())
                .isAnonymous(caseEntity.getIsAnonymous())
                .publishedOn(caseEntity.getPublishedAt())
                .build();

        return new ActiveCasesDTO(
                caseEntity.getClientId().toString(),
                request.getTargetId().toString(),
                request.getStatus().name(),
                caseViewDTO
        );
    }

    private String getCaseTypeName(UUID caseTypeId) {
        return caseTypeService.getCaseTypeName(caseTypeId);
    }

    private UUID getCurrentUserId() {
        String userId = SecurityContextUtil.getCurrentUserId();
        if (userId == null) {
            throw AuthSecurityException.unauthorized("Case Handling Service");
        }
        return UUID.fromString(userId);
    }

}
