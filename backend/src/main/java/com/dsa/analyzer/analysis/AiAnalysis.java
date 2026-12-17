package com.dsa.analyzer.analysis;

import com.dsa.analyzer.common.entity.BaseEntity;
import com.dsa.analyzer.submission.Submission;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "ai_analyses")
public class AiAnalysis extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false, unique = true)
    private Submission submission;

    @Column(name = "mistake_summary", length = 500)
    private String mistakeSummary;

    @Column(nullable = false, columnDefinition = "MEDIUMTEXT")
    private String explanation;

    @Column(name = "failing_reason", columnDefinition = "MEDIUMTEXT")
    private String failingReason;

    @Column(name = "corrected_code", columnDefinition = "MEDIUMTEXT")
    private String correctedCode;

    @Column(name = "optimized_approach", columnDefinition = "MEDIUMTEXT")
    private String optimizedApproach;

    @Column(name = "time_complexity", length = 100)
    private String timeComplexity;

    @Column(name = "space_complexity", length = 100)
    private String spaceComplexity;

    @Column(name = "hints_json", columnDefinition = "TEXT")
    private String hintsJson;

    @Column(name = "model_used", nullable = false, length = 100)
    private String modelUsed;

    @Column(name = "prompt_tokens")
    private Integer promptTokens;

    @Column(name = "completion_tokens")
    private Integer completionTokens;

    public AiAnalysis() {
    }

    public AiAnalysis(Long id, Submission submission, String mistakeSummary, String explanation,
                      String failingReason, String correctedCode, String optimizedApproach,
                      String timeComplexity, String spaceComplexity, String hintsJson,
                      String modelUsed, Integer promptTokens, Integer completionTokens) {
        this.id = id;
        this.submission = submission;
        this.mistakeSummary = mistakeSummary;
        this.explanation = explanation;
        this.failingReason = failingReason;
        this.correctedCode = correctedCode;
        this.optimizedApproach = optimizedApproach;
        this.timeComplexity = timeComplexity;
        this.spaceComplexity = spaceComplexity;
        this.hintsJson = hintsJson;
        this.modelUsed = modelUsed;
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Submission submission;
        private String mistakeSummary;
        private String explanation;
        private String failingReason;
        private String correctedCode;
        private String optimizedApproach;
        private String timeComplexity;
        private String spaceComplexity;
        private String hintsJson;
        private String modelUsed;
        private Integer promptTokens;
        private Integer completionTokens;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder submission(Submission submission) {
            this.submission = submission;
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

        public Builder hintsJson(String hintsJson) {
            this.hintsJson = hintsJson;
            return this;
        }

        public Builder modelUsed(String modelUsed) {
            this.modelUsed = modelUsed;
            return this;
        }

        public Builder promptTokens(Integer promptTokens) {
            this.promptTokens = promptTokens;
            return this;
        }

        public Builder completionTokens(Integer completionTokens) {
            this.completionTokens = completionTokens;
            return this;
        }

        public AiAnalysis build() {
            return new AiAnalysis(id, submission, mistakeSummary, explanation, failingReason, correctedCode, optimizedApproach, timeComplexity, spaceComplexity, hintsJson, modelUsed, promptTokens, completionTokens);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Submission getSubmission() {
        return submission;
    }

    public void setSubmission(Submission submission) {
        this.submission = submission;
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

    public String getHintsJson() {
        return hintsJson;
    }

    public void setHintsJson(String hintsJson) {
        this.hintsJson = hintsJson;
    }

    public String getModelUsed() {
        return modelUsed;
    }

    public void setModelUsed(String modelUsed) {
        this.modelUsed = modelUsed;
    }

    public Integer getPromptTokens() {
        return promptTokens;
    }

    public void setPromptTokens(Integer promptTokens) {
        this.promptTokens = promptTokens;
    }

    public Integer getCompletionTokens() {
        return completionTokens;
    }

    public void setCompletionTokens(Integer completionTokens) {
        this.completionTokens = completionTokens;
    }
}
