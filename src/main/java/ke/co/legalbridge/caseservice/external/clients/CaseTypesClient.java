package ke.co.legalbridge.caseservice.external.clients;

import ke.co.legalbridge.caseservice.external.request.CaseTypesDTO;
import ke.co.legalbridge.caseservice.fallbacks.CaseTypeClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "profile-service", url = "http://localhost:8081/api", fallback = CaseTypeClientFallback.class)
public interface CaseTypesClient {

    @GetMapping("/case-types/getall")
    CaseTypesDTO getAllCaseTypes();

}
