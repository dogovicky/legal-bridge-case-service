package ke.co.legalbridge.caseservice.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import ke.co.legalbridge.caseservice.dto.request.CreateCaseDTO;
import ke.co.legalbridge.caseservice.service.CaseManagementService;
import ke.co.legalbridge.sharedlibraries.response.ApiResponse;
import ke.co.legalbridge.sharedlibraries.response.ResponseEntityBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/case/")
@RequiredArgsConstructor
@Tag(name = "Case Management Service", description = "Handles all Case related requests")
@PreAuthorize("hasRole('CLIENT')")
public class CaseManagementController {

    private final CaseManagementService caseManagementService;

    @PostMapping("/create-case")
    public ResponseEntity<ApiResponse<String>> createCase(@RequestBody CreateCaseDTO caseDTO) {
        return ResponseEntityBuilder.ok(caseManagementService.createCase(caseDTO)).build();
    }

}
