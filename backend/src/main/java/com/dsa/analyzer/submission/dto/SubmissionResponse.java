package com.dsa.analyzer.submission.dto;

import com.dsa.analyzer.analysis.dto.AiAnalysisResponse;
import com.dsa.analyzer.execution.ExecutionStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SubmissionResponse {

    private Long id;
    private Long problemId;
    private String problemTitle;
    private String problemSlug;
    private String language;
    private String sourceCode;
    private ExecutionStatus status;
    private Integer executionTimeMs;
    private Integer memoryUsedKb;
    private int passedTestCases;
    private int totalTestCases;
    private String compileOutput;
    private Instant createdAt;
    private boolean hasAnalysis;
    private AiAnalysisResponse analysis;
    private List<SubmissionResultResponse> results = new ArrayList<>();

    public SubmissionResponse() {
    }

    public SubmissionResponse(Long id, Long problemId, String problemTitle, String problemSlug,
                              String language, String sourceCode, ExecutionStatus status,
                              Integer executionTimeMs, Integer memoryUsedKb, int passedTestCases,
                              int totalTestCases, String compileOutput, Instant createdAt,
                              boolean hasAnalysis, AiAnalysisResponse analysis,
                              List<SubmissionResultResponse> results) {
        this.id = id;
        this.problemId = problemId;
        this.problemTitle = problemTitle;
        this.problemSlug = problemSlug;
        this.language = language;
        this.sourceCode = sourceCode;
        this.status = status;
        this.executionTimeMs = executionTimeMs;
        this.memoryUsedKb = memoryUsedKb;
        this.passedTestCases = passedTestCases;
        this.totalTestCases = totalTestCases;
        this.compileOutput = compileOutput;
        this.createdAt = createdAt;
        this.hasAnalysis = hasAnalysis;
        this.analysis = analysis;
        if (results != null) {
            this.results = results;
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long problemId;
        private String problemTitle;
        private String problemSlug;
        private String language;
        private String sourceCode;
        private ExecutionStatus status;
        private Integer executionTimeMs;
        private Integer memoryUsedKb;
        private int passedTestCases;
        private int totalTestCases;
        private String compileOutput;
        private Instant createdAt;
        private boolean hasAnalysis;
        private AiAnalysisResponse analysis;
        private List<SubmissionResultResponse> results = new ArrayList<>();

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder problemId(Long problemId) {
            this.problemId = problemId;
            return this;
        }

        public Builder problemTitle(String problemTitle) {
            this.problemTitle = problemTitle;
            return this;
        }

        public Builder problemSlug(String problemSlug) {
            this.problemSlug = problemSlug;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public Builder sourceCode(String sourceCode) {
            this.sourceCode = sourceCode;
            return this;
        }

        public Builder status(ExecutionStatus status) {
            this.status = status;
            return this;
        }

        public Builder executionTimeMs(Integer executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
            return this;
        }

        public Builder memoryUsedKb(Integer memoryUsedKb) {
            this.memoryUsedKb = memoryUsedKb;
            return this;
        }

        public Builder passedTestCases(int passedTestCases) {
            this.passedTestCases = passedTestCases;
            return this;
        }

        public Builder totalTestCases(int totalTestCases) {
            this.totalTestCases = totalTestCases;
            return this;
        }

        public Builder compileOutput(String compileOutput) {
            this.compileOutput = compileOutput;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder hasAnalysis(boolean hasAnalysis) {
            this.hasAnalysis = hasAnalysis;
            return this;
        }

        public Builder analysis(AiAnalysisResponse analysis) {
            this.analysis = analysis;
            return this;
        }

        public Builder results(List<SubmissionResultResponse> results) {
            if (results != null) {
                this.results = results;
            }
            return this;
        }

        public SubmissionResponse build() {
            return new SubmissionResponse(id, problemId, problemTitle, problemSlug, language, sourceCode, status, executionTimeMs, memoryUsedKb, passedTestCases, totalTestCases, compileOutput, createdAt, hasAnalysis, analysis, results);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProblemId() {
        return problemId;
    }

    public void setProblemId(Long problemId) {
        this.problemId = problemId;
    }

    public String getProblemTitle() {
        return problemTitle;
    }

    public void setProblemTitle(String problemTitle) {
        this.problemTitle = problemTitle;
    }

    public String getProblemSlug() {
        return problemSlug;
    }

    public void setProblemSlug(String problemSlug) {
        this.problemSlug = problemSlug;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }

    public Integer getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(Integer executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public Integer getMemoryUsedKb() {
        return memoryUsedKb;
    }

    public void setMemoryUsedKb(Integer memoryUsedKb) {
        this.memoryUsedKb = memoryUsedKb;
    }

    public int getPassedTestCases() {
        return passedTestCases;
    }

    public void setPassedTestCases(int passedTestCases) {
        this.passedTestCases = passedTestCases;
    }

    public int getTotalTestCases() {
        return totalTestCases;
    }

    public void setTotalTestCases(int totalTestCases) {
        this.totalTestCases = totalTestCases;
    }

    public String getCompileOutput() {
        return compileOutput;
    }

    public void setCompileOutput(String compileOutput) {
        this.compileOutput = compileOutput;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<SubmissionResultResponse> getResults() {
        return results;
    }

    public void setResults(List<SubmissionResultResponse> results) {
        this.results = results;
    }

    public boolean isHasAnalysis() {
        return hasAnalysis;
    }

    public void setHasAnalysis(boolean hasAnalysis) {
        this.hasAnalysis = hasAnalysis;
    }

    public AiAnalysisResponse getAnalysis() {
        return analysis;
    }

    public void setAnalysis(AiAnalysisResponse analysis) {
        this.analysis = analysis;
    }
}
