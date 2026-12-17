package com.dsa.analyzer.problem.dto;

import com.dsa.analyzer.problem.Difficulty;
import com.dsa.analyzer.problem.Problem;

import java.time.Instant;

public class ProblemSummaryResponse {

    private Long id;
    private String title;
    private String slug;
    private Difficulty difficulty;
    private String tags;
    private int timeLimitMs;
    private int memoryLimitKb;
    private Instant createdAt;

    public ProblemSummaryResponse() {
    }

    public ProblemSummaryResponse(Long id, String title, String slug, Difficulty difficulty,
                                  String tags, int timeLimitMs, int memoryLimitKb, Instant createdAt) {
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.difficulty = difficulty;
        this.tags = tags;
        this.timeLimitMs = timeLimitMs;
        this.memoryLimitKb = memoryLimitKb;
        this.createdAt = createdAt;
    }

    public static ProblemSummaryResponse fromProblem(Problem p) {
        if (p == null) return null;
        return new ProblemSummaryResponse(
                p.getId(),
                p.getTitle(),
                p.getSlug(),
                p.getDifficulty(),
                p.getTags(),
                p.getTimeLimitMs(),
                p.getMemoryLimitKb(),
                p.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public int getTimeLimitMs() {
        return timeLimitMs;
    }

    public void setTimeLimitMs(int timeLimitMs) {
        this.timeLimitMs = timeLimitMs;
    }

    public int getMemoryLimitKb() {
        return memoryLimitKb;
    }

    public void setMemoryLimitKb(int memoryLimitKb) {
        this.memoryLimitKb = memoryLimitKb;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
