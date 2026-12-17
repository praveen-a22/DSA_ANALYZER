package com.dsa.analyzer.dashboard.dto;

public class DifficultyStatDto {
    private String difficulty;
    private long solvedCount;
    private long totalCount;

    public DifficultyStatDto() {
    }

    public DifficultyStatDto(String difficulty, long solvedCount, long totalCount) {
        this.difficulty = difficulty;
        this.solvedCount = solvedCount;
        this.totalCount = totalCount;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public long getSolvedCount() {
        return solvedCount;
    }

    public void setSolvedCount(long solvedCount) {
        this.solvedCount = solvedCount;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }
}
