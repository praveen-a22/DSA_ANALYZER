package com.dsa.analyzer.submission.dto;

import com.dsa.analyzer.execution.ExecutionStatus;

import java.time.Instant;

public class SubmissionSummaryResponse {

    private Long id;
    private Long problemId;
    private String problemTitle;
    private String problemSlug;
    private String language;
    private ExecutionStatus status;
    private Integer executionTimeMs;
    private Integer memoryUsedKb;
    private int passedTestCases;
    private int totalTestCases;
    private Instant createdAt;
    private boolean hasAnalysis;

    public SubmissionSummaryResponse() {
    }

    public SubmissionSummaryResponse(Long id, Long problemId, String problemTitle, String problemSlug,
                                   String language, ExecutionStatus status, Integer executionTimeMs,
                                   Integer memoryUsedKb, int passedTestCases, int totalTestCases,
                                   Instant createdAt, boolean hasAnalysis) {
        this.id = id;
        this.problemId = problemId;
        this.problemTitle = problemTitle;
        this.problemSlug = problemSlug;
        this.language = language;
        this.status = status;
        this.executionTimeMs = executionTimeMs;
        this.memoryUsedKb = memoryUsedKb;
        this.passedTestCases = passedTestCases;
        this.totalTestCases = totalTestCases;
        this.createdAt = createdAt;
        this.hasAnalysis = hasAnalysis;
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
        private ExecutionStatus status;
        private Integer executionTimeMs;
        private Integer memoryUsedKb;
        private int passedTestCases;
        private int totalTestCases;
        private Instant createdAt;
        private boolean hasAnalysis;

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

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder hasAnalysis(boolean hasAnalysis) {
            this.hasAnalysis = hasAnalysis;
            return this;
        }

        public SubmissionSummaryResponse build() {
            return new SubmissionSummaryResponse(id, problemId, problemTitle, problemSlug, language, status, executionTimeMs, memoryUsedKb, passedTestCases, totalTestCases, createdAt, hasAnalysis);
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isHasAnalysis() {
        return hasAnalysis;
    }

    public void setHasAnalysis(boolean hasAnalysis) {
        this.hasAnalysis = hasAnalysis;
    }
}
