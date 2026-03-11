package ke.co.legalbridge.caseservice.service;

import ke.co.legalbridge.caseservice.clients.profileservice.CaseTypesClient;
import ke.co.legalbridge.caseservice.dto.clients.CaseTypeDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaseTypeService {

    private final CaseTypesClient caseTypesClient;

    @EventListener(ApplicationReadyEvent.class)
    @Cacheable(value = "caseTypes", key = "'all'")
    public Set<CaseTypeDTO> getAllCaseTypes() {
        log.info("========= Getting case types =========");
        return caseTypesClient.getAllCaseTypes().caseTypes();
    }

}
