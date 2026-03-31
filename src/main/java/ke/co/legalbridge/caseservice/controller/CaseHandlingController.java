package ke.co.legalbridge.caseservice.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestDTO;
import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestResponseDTO;
import ke.co.legalbridge.caseservice.service.CaseHandlingService;
import ke.co.legalbridge.sharedlibraries.response.ApiResponse;
import ke.co.legalbridge.sharedlibraries.response.ResponseEntityBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/case")
@Slf4j
@Tag(name = "Case Handling Service", description = "Handles Case handling requests")
@RequiredArgsConstructor
public class CaseHandlingController {

    private final CaseHandlingService caseHandlingService;

    @PostMapping("/send-handle-request")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ApiResponse<String>> sendHandleRequest(@RequestBody HandleRequestDTO requestDTO) {
        return ResponseEntityBuilder.ok(caseHandlingService.sendHandleRequest(requestDTO)).build();
    }

    @PostMapping("/handle-request-response")
    @PreAuthorize("hasAnyRole('LAWYER', 'LAW_FIRM')")
    public ResponseEntity<ApiResponse<String>> returnHandleRequestResponse(@RequestBody HandleRequestResponseDTO responseDTO) {
        return ResponseEntityBuilder.ok(caseHandlingService.returnHandleResponse(responseDTO)).build();
    }

}
