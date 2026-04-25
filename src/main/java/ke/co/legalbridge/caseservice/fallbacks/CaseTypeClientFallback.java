package ke.co.legalbridge.caseservice.fallbacks;

import ke.co.legalbridge.caseservice.external.clients.CaseTypesClient;
import ke.co.legalbridge.caseservice.external.request.CaseTypesDTO;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class CaseTypeClientFallback implements CaseTypesClient {

    public CaseTypesDTO getAllCaseTypes() {
        return new CaseTypesDTO(Collections.emptySet());
    }

}
