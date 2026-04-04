package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestResponseDTO;
import ke.co.legalbridge.caseservice.exceptions.CaseNotFoundException;
import ke.co.legalbridge.caseservice.exceptions.HandleRequestNotFound;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import ke.co.legalbridge.caseservice.model.enums.HandleRequestStatus;
import ke.co.legalbridge.caseservice.repository.CaseHandleRequestRepository;
import ke.co.legalbridge.caseservice.repository.CaseRepository;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.enums.ErrorCode;
import ke.co.legalbridge.sharedlibraries.exceptions.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;


import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CaseHandlingResponseServiceTest {

    @Mock private CaseRepository caseRepository;
    @Mock private CaseHandleRequestRepository requestRepository;
    @InjectMocks private CaseHandlingService caseHandlingService;

    private static final UUID CASE_ID = UUID.randomUUID();
    private static final UUID TARGET_ID = UUID.randomUUID();
    private static final UUID OTHER_TARGET_ID = UUID.randomUUID();
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-03-19T10:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(caseHandlingService, "clock", FIXED_CLOCK);
    }

    // ================== Happy path: Accept =======================
    //@Test
    void shouldAcceptRequestAndAssignCase() {
        Case caseEntity = buildCase(CaseStatus.OPEN);
        CaseHandleRequest request = buildRequest(HandleRequestStatus.PENDING, plusDays(7));
        HandleRequestResponseDTO response = buildDTO("ACCEPTED");

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(caseEntity));
        when(requestRepository.findByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(Optional.of(request));

        caseHandlingService.returnHandleResponse(response);

        assertThat(request.getStatus()).isEqualTo(HandleRequestStatus.ACCEPTED);
        assertThat(request.getExpiresAt()).isNull();
        assertThat(caseEntity.getCaseStatus()).isEqualTo(CaseStatus.ASSIGNED);

        verify(requestRepository).save(request);
        verify(caseRepository).save(caseEntity);
        verify(requestRepository).cancelOtherRequests(CASE_ID, TARGET_ID);
    }

    // ================== Happy path: Reject =================
    //@Test
    void shouldRejectRequestWithoutAssigningCase() {
        Case caseEntity = buildCase(CaseStatus.OPEN);
        CaseHandleRequest request = buildRequest(HandleRequestStatus.PENDING, plusDays(7));
        HandleRequestResponseDTO response = buildDTO("REJECTED");

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(caseEntity));
        when(requestRepository.findByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(Optional.of(request));

        caseHandlingService.returnHandleResponse(response);

        assertThat(request.getStatus()).isEqualTo(HandleRequestStatus.REJECTED);
        assertThat(caseEntity.getCaseStatus()).isEqualTo(CaseStatus.OPEN); // unchanged
        verify(caseRepository, never()).save(any());
        verify(requestRepository, never()).cancelOtherRequests(any(), any());

    }

    // ================= Case Checks =================
    //@Test
    void shouldThrowWhenCaseNotFound() {
        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> caseHandlingService.returnHandleResponse(buildDTO("ACCEPTED")))
                .isInstanceOf(CaseNotFoundException.class);

        verifyNoInteractions(requestRepository);
    }

    //@ParameterizedTest
    @EnumSource(value = CaseStatus.class, names = {"OPEN"}, mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowWhenCaseIsNotOpen(CaseStatus status) {
        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(buildCase(status)));

        assertThatThrownBy(() -> caseHandlingService.returnHandleResponse(buildDTO("ACCEPTED")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.CASE_ALREADY_ASSIGNED.getMessage());
    }

    // ================== Request Checks ====================
   // @Test
    void shouldThrowWhenRequestNotFound() {
        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(buildCase(CaseStatus.OPEN)));
        when(requestRepository.findByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> caseHandlingService.returnHandleResponse(buildDTO("ACCEPTED")))
                .isInstanceOf(HandleRequestNotFound.class);
    }

   // @ParameterizedTest
    @EnumSource(value = HandleRequestStatus.class, names = {"PENDING"}, mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowWhenRequestIsNotPending(HandleRequestStatus status) {
        CaseHandleRequest request = buildRequest(status, plusDays(7));

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(buildCase(CaseStatus.OPEN)));
        when(requestRepository.findByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> caseHandlingService.returnHandleResponse(buildDTO("ACCEPTED")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.CASE_ALREADY_ASSIGNED.getMessage());
    }

   // @Test
    void shouldThrowWhenRequestIsExpired() {
        CaseHandleRequest request = buildRequest(HandleRequestStatus.PENDING, minusDays(1)); // expired

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(buildCase(CaseStatus.OPEN)));
        when(requestRepository.findByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> caseHandlingService.returnHandleResponse(buildDTO("ACCEPTED")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.CONFLICT.getMessage());
    }

    // ================== Invalid Status ==================
    //@Test
    void shouldThrowOnInvalidStatus() {
        CaseHandleRequest request = buildRequest(HandleRequestStatus.PENDING, plusDays(7));

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(buildCase(CaseStatus.OPEN)));
        when(requestRepository.findByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> caseHandlingService.returnHandleResponse(buildDTO("INVALID_STATUS")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.INVALID_ENUM_VALUE.getMessage());
    }

    // =================== Builders =========================
    private Case buildCase(CaseStatus status) {
        Case c = new Case();
        c.setId(CASE_ID);
        c.setCaseStatus(status);
        return c;
    }

    private CaseHandleRequest buildRequest(HandleRequestStatus status, LocalDateTime expiresAt) {
        return CaseHandleRequest.builder()
                .caseEntity(buildCase(CaseStatus.OPEN))
                .targetId(TARGET_ID)
                .status(status)
                .expiresAt(expiresAt)
                .build();
    }

    private HandleRequestResponseDTO buildDTO(String status) {
        return new HandleRequestResponseDTO(CASE_ID, TARGET_ID, UUID.randomUUID(), status, UUID.randomUUID());
    }

    private LocalDateTime plusDays(int days) {
        return LocalDateTime.now(FIXED_CLOCK).plusDays(days);
    }

    private LocalDateTime minusDays(int days) {
        return LocalDateTime.now(FIXED_CLOCK).minusDays(days);
    }

}
