package com.dsa.analyzer.submission;

import com.dsa.analyzer.common.dto.ApiResponse;
import com.dsa.analyzer.common.dto.PageResponse;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.submission.dto.CreateSubmissionRequest;
import com.dsa.analyzer.submission.dto.SubmissionResponse;
import com.dsa.analyzer.submission.dto.SubmissionSummaryResponse;
import com.dsa.analyzer.user.Role;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    /**
     * Submits code for execution against all test cases.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @Valid @RequestBody CreateSubmissionRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        SubmissionResponse response = submissionService.submit(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Submission evaluated successfully", response));
    }

    /**
     * Retrieves filtered and paginated submission history for the authenticated user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SubmissionSummaryResponse>>> getSubmissions(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long problemId,
            @RequestParam(required = false) ExecutionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant dateTo,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        var page = submissionService.getSubmissionsForUser(currentUser.getId(), problemId, status, dateFrom, dateTo, pageable);
        return ResponseEntity.ok(ApiResponse.success("Submissions retrieved successfully", PageResponse.fromPage(page)));
    }

    /**
     * Retrieves detail for a specific submission (with ownership or admin check).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getSubmissionById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(Role.ROLE_ADMIN.name()));

        SubmissionResponse response = submissionService.getSubmissionById(id, currentUser.getId(), isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Submission details retrieved successfully", response));
    }
}
