package com.dsa.analyzer.analysis.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class AiAnalysisResponse {

    private Long id;
    private Long submissionId;
    private String mistakeSummary;
    private String explanation;
    private String failingReason;
    private String correctedCode;
    private String optimizedApproach;
    private String timeComplexity;
    private String spaceComplexity;
    private List<String> hints = new ArrayList<>();
    private String modelUsed;
    private Instant createdAt;

    public AiAnalysisResponse() {
    }

    public AiAnalysisResponse(Long id, Long submissionId, String mistakeSummary, String explanation,
                              String failingReason, String correctedCode, String optimizedApproach,
                              String timeComplexity, String spaceComplexity, List<String> hints,
                              String modelUsed, Instant createdAt) {
        this.id = id;
        this.submissionId = submissionId;
        this.mistakeSummary = mistakeSummary;
        this.explanation = explanation;
        this.failingReason = failingReason;
        this.correctedCode = correctedCode;
        this.optimizedApproach = optimizedApproach;
        this.timeComplexity = timeComplexity;
        this.spaceComplexity = spaceComplexity;
        if (hints != null) {
            this.hints = hints;
        }
        this.modelUsed = modelUsed;
        this.createdAt = createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long submissionId;
        private String mistakeSummary;
        private String explanation;
        private String failingReason;
        private String correctedCode;
        private String optimizedApproach;
        private String timeComplexity;
        private String spaceComplexity;
        private List<String> hints = new ArrayList<>();
        private String modelUsed;
        private Instant createdAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder submissionId(Long submissionId) {
            this.submissionId = submissionId;
            return this;
        }

        public Builder mistakeSummary(String mistakeSummary) {
            this.mistakeSummary = mistakeSummary;
            return this;
        }

        public Builder explanation(String explanation) {
            this.explanation = explanation;
            return this;
        }

        public Builder failingReason(String failingReason) {
            this.failingReason = failingReason;
            return this;
        }

        public Builder correctedCode(String correctedCode) {
            this.correctedCode = correctedCode;
            return this;
        }

        public Builder optimizedApproach(String optimizedApproach) {
            this.optimizedApproach = optimizedApproach;
            return this;
        }

        public Builder timeComplexity(String timeComplexity) {
            this.timeComplexity = timeComplexity;
            return this;
        }

        public Builder spaceComplexity(String spaceComplexity) {
            this.spaceComplexity = spaceComplexity;
            return this;
        }

        public Builder hints(List<String> hints) {
            if (hints != null) {
                this.hints = hints;
            }
            return this;
        }

        public Builder modelUsed(String modelUsed) {
            this.modelUsed = modelUsed;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public AiAnalysisResponse build() {
            return new AiAnalysisResponse(id, submissionId, mistakeSummary, explanation, failingReason, correctedCode, optimizedApproach, timeComplexity, spaceComplexity, hints, modelUsed, createdAt);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public String getMistakeSummary() {
        return mistakeSummary;
    }

    public void setMistakeSummary(String mistakeSummary) {
        this.mistakeSummary = mistakeSummary;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getFailingReason() {
        return failingReason;
    }

    public void setFailingReason(String failingReason) {
        this.failingReason = failingReason;
    }

    public String getCorrectedCode() {
        return correctedCode;
    }

    public void setCorrectedCode(String correctedCode) {
        this.correctedCode = correctedCode;
    }

    public String getOptimizedApproach() {
        return optimizedApproach;
    }

    public void setOptimizedApproach(String optimizedApproach) {
        this.optimizedApproach = optimizedApproach;
    }

    public String getTimeComplexity() {
        return timeComplexity;
    }

    public void setTimeComplexity(String timeComplexity) {
        this.timeComplexity = timeComplexity;
    }

    public String getSpaceComplexity() {
        return spaceComplexity;
    }

    public void setSpaceComplexity(String spaceComplexity) {
        this.spaceComplexity = spaceComplexity;
    }

    public List<String> getHints() {
        return hints;
    }

    public void setHints(List<String> hints) {
        this.hints = hints;
    }

    public String getModelUsed() {
        return modelUsed;
    }

    public void setModelUsed(String modelUsed) {
        this.modelUsed = modelUsed;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
