package ke.co.legalbridge.caseservice.clients.profileservice;

import ke.co.legalbridge.caseservice.dto.feignclients.CaseTypesDTO;
import ke.co.legalbridge.caseservice.fallbacks.CaseTypeClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "profile-service", url = "http://profile-service:8081/api", fallback = CaseTypeClientFallback.class)
public interface CaseTypesClient {

    @GetMapping("/case-types/getall")
    CaseTypesDTO getAllCaseTypes();

}
