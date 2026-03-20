package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestDTO;
import ke.co.legalbridge.caseservice.exceptions.CaseNotFoundException;
import ke.co.legalbridge.caseservice.model.Case;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CaseHandlingRequestServiceTest {

    @Mock private CaseRepository caseRepository;
    @Mock private CaseHandleRequestRepository requestRepository;

    @InjectMocks private CaseHandlingService caseHandlingService;

    private static final UUID CASE_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID TARGET_ID = UUID.randomUUID();
    private static final UUID CASE_TYPE_ID = UUID.randomUUID();
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-03-19T10:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(caseHandlingService, "clock", FIXED_CLOCK);
    }

    // --- Happy Path --------------------------------
    @Test
    void shouldSendHandleRequestSuccessfully() {
        Case caseEntity = buildCase(CaseStatus.OPEN);
        HandleRequestDTO dto = buildDTO();

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(caseEntity));
        when(requestRepository.existsByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(false);

        String result = caseHandlingService.sendHandleRequest(dto);

        assertThat(result).isEqualTo("Request sent successfully");
        verify(requestRepository).save(argThat(r ->
                r.getClientId().equals(CLIENT_ID)
                && r.getTargetId().equals(TARGET_ID)
                && r.getStatus() == HandleRequestStatus.PENDING
                && r.getExpiresAt().equals(r.getCreatedAt().plusDays(7))
        ));
    }

    // --- Case Not Found ------------------------
    @Test
    void shouldThrowWhenCaseNotFound() {
        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> caseHandlingService.sendHandleRequest(buildDTO()))
                .isInstanceOf(CaseNotFoundException.class)
                .hasMessage("Case not found");

        verifyNoInteractions(requestRepository);
    }

    // ---- Ownership Check -----------------------------
    @Test
    void shouldThrowWhenClientDoesNotOwnCase() {
        Case caseEntity = buildCase(CaseStatus.OPEN);
        caseEntity.setClientId(UUID.randomUUID()); // different user

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(caseEntity));

        assertThatThrownBy(() -> caseHandlingService.sendHandleRequest(buildDTO()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.UNAUTHORIZED_ACCESS.getMessage());

        verifyNoInteractions(requestRepository);
    }

    // -- Case Status Check ------------------
    @ParameterizedTest
    @EnumSource(value = CaseStatus.class, names = {"OPEN"}, mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowWhenCaseIsNotOpen(CaseStatus status) {
        Case caseEntity = buildCase(status);

        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(caseEntity));

        assertThatThrownBy(() -> caseHandlingService.sendHandleRequest(buildDTO()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.CASE_NOT_ACTIVE.getMessage());

        verifyNoInteractions(requestRepository);
    }

    // --- Duplicate Prevention ---------------------
    @Test
    void shouldReturnDuplicateMessageWhenRequestAlreadyExists() {
        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(buildCase(CaseStatus.OPEN)));
        when(requestRepository.existsByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(true);

        String result = caseHandlingService.sendHandleRequest(buildDTO());

        assertThat(result).isEqualTo("Request already exists, please wait for the response");
        verify(requestRepository, never()).save(any());
    }

    @Test
    void shouldHandleRaceConditionDuplicateOnSave() {
        when(caseRepository.findById(CASE_ID)).thenReturn(Optional.of(buildCase(CaseStatus.OPEN)));
        when(requestRepository.existsByCaseEntity_IdAndTargetId(CASE_ID, TARGET_ID)).thenReturn(false);
        doThrow(DataIntegrityViolationException.class).when(requestRepository).save(any());

        String result = caseHandlingService.sendHandleRequest(buildDTO());

        assertThat(result).isEqualTo("Request already exists, please wait for the response");
    }


    // --- Builders --------------------------------
    private Case buildCase(CaseStatus status) {
        Case c = new Case();
        c.setId(CASE_ID);
        c.setClientId(CLIENT_ID);
        c.setCaseStatus(status);
        return c;
    }

    private HandleRequestDTO buildDTO() {
        return new HandleRequestDTO(CASE_ID, CLIENT_ID, TARGET_ID, CASE_TYPE_ID);
    }
}
