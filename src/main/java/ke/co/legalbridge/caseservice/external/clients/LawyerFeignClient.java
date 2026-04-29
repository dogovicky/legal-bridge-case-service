package ke.co.legalbridge.caseservice.external.clients;

import ke.co.legalbridge.caseservice.configuration.FeignClientConfig;
import ke.co.legalbridge.caseservice.external.response.LawyerProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "lawyer-profile-service", url = "http://localhost:8081/api/v1", configuration = FeignClientConfig.class)
public interface LawyerFeignClient {

    @GetMapping("/lawyer/{lawyerId}")
    LawyerProfileResponse getLawyerProfile(@PathVariable UUID lawyerId);

    @GetMapping("/lawyer/user/{lawyerUserId}")
    LawyerProfileResponse getLawyerProfileByUserId(@PathVariable UUID lawyerUserId);

}
