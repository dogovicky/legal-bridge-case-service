package ke.co.legalbridge.caseservice.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import ke.co.legalbridge.caseservice.dto.request.CreateCaseDTO;
import ke.co.legalbridge.caseservice.dto.request.DeleteCaseRequestDTO;
import ke.co.legalbridge.caseservice.dto.request.UpdateCaseStatusDTO;
import ke.co.legalbridge.caseservice.dto.response.CaseViewDTO;
import ke.co.legalbridge.caseservice.service.CaseManagementService;
import ke.co.legalbridge.sharedlibraries.response.ApiResponse;
import ke.co.legalbridge.sharedlibraries.response.ResponseEntityBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/case")
@RequiredArgsConstructor
@Tag(name = "Case Management Service", description = "Handles all Case management related requests from clients.")
public class CaseManagementController {

    private final CaseManagementService caseManagementService;

    @PostMapping("/create-case")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<String>> createCase(@RequestBody CreateCaseDTO caseDTO) {
        return ResponseEntityBuilder.ok(caseManagementService.createCase(caseDTO)).build();
    }

    @GetMapping("/my-cases")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<List<CaseViewDTO>>> getAllClientCases() {
        return ResponseEntityBuilder.ok(caseManagementService.clientCases()).build();
    }

    @GetMapping("/{caseNumber}")
    @PreAuthorize("hasAnyRole('LAWYER', 'CLIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<CaseViewDTO>> viewCaseDetails(@PathVariable String caseNumber) {
        return ResponseEntityBuilder.ok(caseManagementService.viewCaseDetails(caseNumber)).build();
    }

    @DeleteMapping("/delete-case")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<String>> deleteCase(@RequestBody DeleteCaseRequestDTO requestDTO) {
        return ResponseEntityBuilder.ok(caseManagementService.deleteCaseByCaseNumber(requestDTO)).build();
    }

    @PostMapping("/update-case-status")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<CaseViewDTO>> updateCaseStatus(@RequestBody UpdateCaseStatusDTO caseStatusDTO) {
        return ResponseEntityBuilder.ok(caseManagementService.updateCaseStatus(caseStatusDTO)).build();
    }

}
