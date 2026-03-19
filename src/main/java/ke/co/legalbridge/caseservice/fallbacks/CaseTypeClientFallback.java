package ke.co.legalbridge.caseservice.fallbacks;

import ke.co.legalbridge.caseservice.clients.profileservice.CaseTypesClient;
import ke.co.legalbridge.caseservice.dto.feignclients.CaseTypesDTO;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class CaseTypeClientFallback implements CaseTypesClient {

    public CaseTypesDTO getAllCaseTypes() {
        return new CaseTypesDTO(Collections.emptySet());
    }

}
