package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.dto.request.CreateCaseDTO;
import ke.co.legalbridge.caseservice.mappers.CaseMapper;
import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.caseservice.repository.CaseRepository;
import ke.co.legalbridge.caseservice.utils.CaseNumberGenerator;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.security.SecurityContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CaseServiceTest {

    @Mock private CaseRepository caseRepository;
    @Mock private CaseMapper caseMapper;
    @Mock private CaseNumberGenerator numberGenerator;
    @Mock private SecurityContextUtil contextUtil;

    @InjectMocks
    private CreateCaseService caseService;

    @Test
    void shouldCreateCasesSuccessfully() {
        UUID clientId = UUID.randomUUID();
        CreateCaseDTO caseDTO = buildCreateCaseDTO();
        Case mappedCase = new Case();

        when(numberGenerator.generate(any())).thenReturn("CASE-C0012026");
        when(caseMapper.createCaseDtoToCase(caseDTO)).thenReturn(mappedCase);

        caseService.createCase(caseDTO);
        verify(caseRepository).save(argThat(c ->
                c.getClientId().equals(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"))
                && c.getCaseNumber().equals("CASE-C0012026")
                && c.getCaseStatus() == CaseStatus.OPEN
        ));
    }

    @Test
    void shouldSetCorrectDefaultsOnCaseCreation() {
        when(numberGenerator.generate(any())).thenReturn("CASE-C0012026");
        when(caseMapper.createCaseDtoToCase(any())).thenReturn(new Case());

        caseService.createCase(buildCreateCaseDTO());

        verify(caseRepository).save(argThat(c ->
                c.getCaseStatus() == CaseStatus.OPEN
                && c.getCreatedAt() != null
                && c.getUpdatedAt() != null
        ));
    }

    @BeforeEach
    void setUp() {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken("123e4567-e89b-12d3-a456-426614174000",
                        null, List.of(new SimpleGrantedAuthority("ROLE_CLIENT")));

        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private CreateCaseDTO buildCreateCaseDTO() {
        return new CreateCaseDTO(
                UUID.randomUUID(),
                "Test Case",
                "Description",
                "URGENT",
                BigDecimal.valueOf(500.0),
                BigDecimal.valueOf(10000.0),
                "English",
                "Narobi",
                false,
                false
        );
    }

}
