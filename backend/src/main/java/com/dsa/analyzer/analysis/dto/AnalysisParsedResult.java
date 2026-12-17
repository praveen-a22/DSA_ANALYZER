package com.dsa.analyzer.analysis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AnalysisParsedResult {

    private String mistakeSummary;
    private String explanation;
    private String failingReason;
    private String correctedCode;
    private String optimizedApproach;
    private String timeComplexity;
    private String spaceComplexity;
    private List<String> hints = new ArrayList<>();

    public AnalysisParsedResult() {
    }

    public AnalysisParsedResult(String mistakeSummary, String explanation, String failingReason,
                                String correctedCode, String optimizedApproach, String timeComplexity,
                                String spaceComplexity, List<String> hints) {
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
}
