package com.dsa.analyzer.analysis;

import com.dsa.analyzer.analysis.dto.AiAnalysisResponse;
import com.dsa.analyzer.common.dto.ApiResponse;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.user.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/submissions")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /**
     * Generates or returns cached AI diagnostic analysis for a submission.
     */
    @PostMapping("/{id}/analyze")
    public ResponseEntity<ApiResponse<AiAnalysisResponse>> analyzeSubmission(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(Role.ROLE_ADMIN.name()));

        AiAnalysisResponse response = analysisService.analyzeSubmission(id, currentUser.getId(), isAdmin);
        return ResponseEntity.ok(ApiResponse.success("AI analysis completed successfully", response));
    }

    /**
     * Retrieves existing AI analysis for a submission.
     */
    @GetMapping("/{id}/analysis")
    public ResponseEntity<ApiResponse<AiAnalysisResponse>> getAnalysis(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(Role.ROLE_ADMIN.name()));

        AiAnalysisResponse response = analysisService.getAnalysisBySubmissionId(id, currentUser.getId(), isAdmin);
        return ResponseEntity.ok(ApiResponse.success("AI analysis retrieved successfully", response));
    }
}
