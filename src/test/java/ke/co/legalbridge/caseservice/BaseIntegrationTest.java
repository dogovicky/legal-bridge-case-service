package ke.co.legalbridge.caseservice;

import ke.co.legalbridge.caseservice.clients.profileservice.CaseTypesClient;
import ke.co.legalbridge.caseservice.dto.clients.CaseTypeDTO;
import ke.co.legalbridge.caseservice.dto.clients.CaseTypesDTO;
import ke.co.legalbridge.caseservice.service.CaseTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;


import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @MockitoBean
    private CaseTypesClient caseTypesClient;

    @Autowired private CaseTypeService caseTypeService;

    private static final Set<CaseTypeDTO> MOCK_CASE_TYPES = Set.of(
            new CaseTypeDTO(UUID.randomUUID(), "caseType2", "description"),
            new CaseTypeDTO(UUID.randomUUID(), "caseType3", "description"));

    @BeforeEach
    void setUp() {
        when(caseTypesClient.getAllCaseTypes()).thenReturn(new CaseTypesDTO(MOCK_CASE_TYPES));

        caseTypeService.refreshCache();
    }

    @Test
    void testRefreshCache() {
        caseTypeService.refreshCache();
        assertFalse(caseTypeService.getAllCaseTypes().isEmpty());
    }


}
