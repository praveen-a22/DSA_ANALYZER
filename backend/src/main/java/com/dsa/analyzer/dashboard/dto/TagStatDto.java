package com.dsa.analyzer.dashboard.dto;

public class TagStatDto {
    private String tag;
    private long solvedCount;
    private long totalCount;

    public TagStatDto() {
    }

    public TagStatDto(String tag, long solvedCount, long totalCount) {
        this.tag = tag;
        this.solvedCount = solvedCount;
        this.totalCount = totalCount;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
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
