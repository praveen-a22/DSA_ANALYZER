package com.dsa.analyzer.dashboard.dto;

public class DailyActivityDto {
    private String date; // YYYY-MM-DD
    private long count;

    public DailyActivityDto() {
    }

    public DailyActivityDto(String date, long count) {
        this.date = date;
        this.count = count;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
