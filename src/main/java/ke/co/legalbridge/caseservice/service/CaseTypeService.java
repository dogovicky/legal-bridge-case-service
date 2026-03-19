package ke.co.legalbridge.caseservice.service;

import jakarta.annotation.PostConstruct;
import ke.co.legalbridge.caseservice.clients.profileservice.CaseTypesClient;
import ke.co.legalbridge.caseservice.dto.feignclients.CaseTypeDTO;
import ke.co.legalbridge.caseservice.dto.feignclients.CaseTypesDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaseTypeService {

    private final CaseTypesClient caseTypesClient;
    private Map<UUID, String> cache = new ConcurrentHashMap<>();

    public Set<CaseTypeDTO> getAllCaseTypes() {
        log.info("========= Getting case types =========");
        return caseTypesClient.getAllCaseTypes().caseTypes();
    }

    @PostConstruct
    public void loadCache() {
        try {
            refreshCache();
        } catch (Exception ex) {
            log.warn("Could not load case types cache on startup, will retry on next refresh: {}", ex.getMessage());
        }
    }

    @Scheduled(fixedRateString = "${services.case-types.cache-ttl:3600000}")
    public void refreshCache() {
        CaseTypesDTO response = caseTypesClient.getAllCaseTypes();

        if (response == null || response.caseTypes() == null) {
            log.warn("Received null response from profile-service, skipping cache refresh");
            return;
        }

        cache = response.caseTypes().stream()
                .collect(Collectors.toMap(CaseTypeDTO::id, CaseTypeDTO::name));
    }

    public String getCaseTypeName(UUID caseTypeId) {
        return cache.getOrDefault(caseTypeId, "unknown");
    }


}
