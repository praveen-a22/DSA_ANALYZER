package com.dsa.analyzer.dashboard.dto;

import com.dsa.analyzer.submission.dto.SubmissionSummaryResponse;

import java.util.ArrayList;
import java.util.List;

public class DashboardStatsResponse {

    private long totalSubmissions;
    private long problemsSolved;
    private long totalProblems;
    private double acceptanceRate;
    private List<DifficultyStatDto> solvedByDifficulty = new ArrayList<>();
    private List<TagStatDto> solvedByTag = new ArrayList<>();
    private List<DailyActivityDto> submissionsPerDay = new ArrayList<>();
    private int currentStreak;
    private int longestStreak;
    private List<SubmissionSummaryResponse> recentActivity = new ArrayList<>();
    private List<MistakeStatDto> commonMistakes = new ArrayList<>();
    private SuggestedProblemDto suggestedProblem;

    public DashboardStatsResponse() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DashboardStatsResponse response = new DashboardStatsResponse();

        public Builder totalSubmissions(long totalSubmissions) {
            response.totalSubmissions = totalSubmissions;
            return this;
        }

        public Builder problemsSolved(long problemsSolved) {
            response.problemsSolved = problemsSolved;
            return this;
        }

        public Builder totalProblems(long totalProblems) {
            response.totalProblems = totalProblems;
            return this;
        }

        public Builder acceptanceRate(double acceptanceRate) {
            response.acceptanceRate = acceptanceRate;
            return this;
        }

        public Builder solvedByDifficulty(List<DifficultyStatDto> solvedByDifficulty) {
            response.solvedByDifficulty = solvedByDifficulty != null ? solvedByDifficulty : new ArrayList<>();
            return this;
        }

        public Builder solvedByTag(List<TagStatDto> solvedByTag) {
            response.solvedByTag = solvedByTag != null ? solvedByTag : new ArrayList<>();
            return this;
        }

        public Builder submissionsPerDay(List<DailyActivityDto> submissionsPerDay) {
            response.submissionsPerDay = submissionsPerDay != null ? submissionsPerDay : new ArrayList<>();
            return this;
        }

        public Builder currentStreak(int currentStreak) {
            response.currentStreak = currentStreak;
            return this;
        }

        public Builder longestStreak(int longestStreak) {
            response.longestStreak = longestStreak;
            return this;
        }

        public Builder recentActivity(List<SubmissionSummaryResponse> recentActivity) {
            response.recentActivity = recentActivity != null ? recentActivity : new ArrayList<>();
            return this;
        }

        public Builder commonMistakes(List<MistakeStatDto> commonMistakes) {
            response.commonMistakes = commonMistakes != null ? commonMistakes : new ArrayList<>();
            return this;
        }

        public Builder suggestedProblem(SuggestedProblemDto suggestedProblem) {
            response.suggestedProblem = suggestedProblem;
            return this;
        }

        public DashboardStatsResponse build() {
            return response;
        }
    }

    public long getTotalSubmissions() {
        return totalSubmissions;
    }

    public void setTotalSubmissions(long totalSubmissions) {
        this.totalSubmissions = totalSubmissions;
    }

    public long getProblemsSolved() {
        return problemsSolved;
    }

    public void setProblemsSolved(long problemsSolved) {
        this.problemsSolved = problemsSolved;
    }

    public long getTotalProblems() {
        return totalProblems;
    }

    public void setTotalProblems(long totalProblems) {
        this.totalProblems = totalProblems;
    }

    public double getAcceptanceRate() {
        return acceptanceRate;
    }

    public void setAcceptanceRate(double acceptanceRate) {
        this.acceptanceRate = acceptanceRate;
    }

    public List<DifficultyStatDto> getSolvedByDifficulty() {
        return solvedByDifficulty;
    }

    public void setSolvedByDifficulty(List<DifficultyStatDto> solvedByDifficulty) {
        this.solvedByDifficulty = solvedByDifficulty;
    }

    public List<TagStatDto> getSolvedByTag() {
        return solvedByTag;
    }

    public void setSolvedByTag(List<TagStatDto> solvedByTag) {
        this.solvedByTag = solvedByTag;
    }

    public List<DailyActivityDto> getSubmissionsPerDay() {
        return submissionsPerDay;
    }

    public void setSubmissionsPerDay(List<DailyActivityDto> submissionsPerDay) {
        this.submissionsPerDay = submissionsPerDay;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public List<SubmissionSummaryResponse> getRecentActivity() {
        return recentActivity;
    }

    public void setRecentActivity(List<SubmissionSummaryResponse> recentActivity) {
        this.recentActivity = recentActivity;
    }

    public List<MistakeStatDto> getCommonMistakes() {
        return commonMistakes;
    }

    public void setCommonMistakes(List<MistakeStatDto> commonMistakes) {
        this.commonMistakes = commonMistakes;
    }

    public SuggestedProblemDto getSuggestedProblem() {
        return suggestedProblem;
    }

    public void setSuggestedProblem(SuggestedProblemDto suggestedProblem) {
        this.suggestedProblem = suggestedProblem;
    }
}
