package com.dsa.analyzer.execution;

import com.dsa.analyzer.common.dto.ApiResponse;
import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.execution.dto.ExecutionResult;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/execution")
public class ExecutionController {

    private final ExecutionService executionService;

    public ExecutionController(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @PostMapping("/run")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ExecutionResult>> runCode(@Valid @RequestBody ExecutionRequest request) {
        ExecutionResult result = executionService.execute(request);
        return ResponseEntity.ok(ApiResponse.success("Sandbox execution completed", result));
    }
}
