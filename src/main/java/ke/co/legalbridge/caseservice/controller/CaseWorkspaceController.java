package ke.co.legalbridge.caseservice.controller;

import ke.co.legalbridge.caseservice.dto.request.ActiveCasesRequest;
import ke.co.legalbridge.caseservice.dto.response.ActiveCasesDTO;
import ke.co.legalbridge.caseservice.service.CaseWorkspaceService;
import ke.co.legalbridge.sharedlibraries.response.ApiResponse;
import ke.co.legalbridge.sharedlibraries.response.ResponseEntityBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cases")
public class CaseWorkspaceController {

    private final CaseWorkspaceService workspaceService;

    @PostMapping("/active")
    public ResponseEntity<ApiResponse<List<ActiveCasesDTO>>> getActiveCases() {
        return ResponseEntityBuilder.ok(workspaceService.getActiveCases()).build();
    }



}
