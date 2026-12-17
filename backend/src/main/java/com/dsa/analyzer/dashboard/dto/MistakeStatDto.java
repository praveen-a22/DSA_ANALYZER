package com.dsa.analyzer.dashboard.dto;

public class MistakeStatDto {
    private String mistake;
    private long count;

    public MistakeStatDto() {
    }

    public MistakeStatDto(String mistake, long count) {
        this.mistake = mistake;
        this.count = count;
    }

    public String getMistake() {
        return mistake;
    }

    public void setMistake(String mistake) {
        this.mistake = mistake;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
