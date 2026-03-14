package ke.co.legalbridge.caseservice.fallbacks;

import ke.co.legalbridge.caseservice.clients.profileservice.CaseTypesClient;
import ke.co.legalbridge.caseservice.dto.clients.CaseTypesDTO;

import java.util.Collections;
import java.util.List;

public class CaseTypeClientFallback implements CaseTypesClient {

    public CaseTypesDTO getAllCaseTypes() {
        return new CaseTypesDTO(Collections.emptySet());
    }

}
