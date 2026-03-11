package ke.co.legalbridge.caseservice.clients.profileservice;

import ke.co.legalbridge.caseservice.dto.clients.CaseTypesDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "profile-service", url = "http://localhost:8081/api")
public interface CaseTypesClient {

    @GetMapping("/case-types/getall")
    CaseTypesDTO getAllCaseTypes();

}
