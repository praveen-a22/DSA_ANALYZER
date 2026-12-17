package com.dsa.analyzer.problem;

import com.dsa.analyzer.common.dto.ApiResponse;
import com.dsa.analyzer.common.dto.PageResponse;
import com.dsa.analyzer.problem.dto.CreateProblemRequest;
import com.dsa.analyzer.problem.dto.ProblemDetailResponse;
import com.dsa.analyzer.problem.dto.ProblemSummaryResponse;
import com.dsa.analyzer.problem.dto.UpdateProblemRequest;
import com.dsa.analyzer.testcase.dto.CreateTestCaseRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/problems")
public class ProblemController {

    private final ProblemService problemService;

    public ProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProblemSummaryResponse>>> getProblems(
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<ProblemSummaryResponse> response = problemService.getProblems(difficulty, tag, search, pageable);
        return ResponseEntity.ok(ApiResponse.success("Problems retrieved successfully", response));
    }

    @GetMapping("/{idOrSlug}")
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> getProblem(@PathVariable String idOrSlug) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        ProblemDetailResponse response = problemService.getProblemByIdOrSlug(idOrSlug, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Problem retrieved successfully", response));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> createProblem(
            @Valid @RequestBody CreateProblemRequest request) {

        ProblemDetailResponse response = problemService.createProblem(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Problem created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> updateProblem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProblemRequest request) {

        ProblemDetailResponse response = problemService.updateProblem(id, request);
        return ResponseEntity.ok(ApiResponse.success("Problem updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProblem(@PathVariable Long id) {
        problemService.deleteProblem(id);
        return ResponseEntity.ok(ApiResponse.success("Problem deleted successfully", null));
    }

    @PostMapping("/{id}/testcases")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProblemDetailResponse>> addTestCases(
            @PathVariable Long id,
            @Valid @RequestBody List<CreateTestCaseRequest> requests) {

        ProblemDetailResponse response = problemService.addTestCases(id, requests);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Test cases added successfully", response));
    }
}
