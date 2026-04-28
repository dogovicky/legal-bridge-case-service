package ke.co.legalbridge.caseservice.external.clients;

import ke.co.legalbridge.caseservice.external.response.ClientProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "client-profile-service", url = "http://localhost:8081/api/client")
public interface ClientFeignClient {

    @GetMapping("/v1/profile/{clientId}")
    ClientProfileResponse getClientProfile(@PathVariable UUID clientId);

}
