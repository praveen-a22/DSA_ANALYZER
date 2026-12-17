package com.dsa.analyzer.problem.dto;

import com.dsa.analyzer.problem.Difficulty;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.testcase.dto.TestCaseResponse;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProblemDetailResponse {

    private Long id;
    private String title;
    private String slug;
    private String description;
    private Difficulty difficulty;
    private String tags;
    private String constraints;
    private int timeLimitMs;
    private int memoryLimitKb;
    private List<TestCaseResponse> testCases = new ArrayList<>();
    private int totalTestCasesCount;
    private Instant createdAt;

    public ProblemDetailResponse() {
    }

    public ProblemDetailResponse(Long id, String title, String slug, String description,
                                 Difficulty difficulty, String tags, String constraints,
                                 int timeLimitMs, int memoryLimitKb, List<TestCaseResponse> testCases,
                                 int totalTestCasesCount, Instant createdAt) {
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.description = description;
        this.difficulty = difficulty;
        this.tags = tags;
        this.constraints = constraints;
        this.timeLimitMs = timeLimitMs;
        this.memoryLimitKb = memoryLimitKb;
        this.testCases = testCases != null ? testCases : new ArrayList<>();
        this.totalTestCasesCount = totalTestCasesCount;
        this.createdAt = createdAt;
    }

    public static ProblemDetailResponse fromProblem(Problem p, boolean includeHidden) {
        if (p == null) return null;

        List<TestCaseResponse> visibleCases = p.getTestCases().stream()
                .filter(tc -> includeHidden || tc.isSample())
                .map(TestCaseResponse::fromTestCase)
                .collect(Collectors.toList());

        return new ProblemDetailResponse(
                p.getId(),
                p.getTitle(),
                p.getSlug(),
                p.getDescription(),
                p.getDifficulty(),
                p.getTags(),
                p.getConstraints(),
                p.getTimeLimitMs(),
                p.getMemoryLimitKb(),
                visibleCases,
                p.getTestCases().size(),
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getConstraints() {
        return constraints;
    }

    public void setConstraints(String constraints) {
        this.constraints = constraints;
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

    public List<TestCaseResponse> getTestCases() {
        return testCases;
    }

    public void setTestCases(List<TestCaseResponse> testCases) {
        this.testCases = testCases;
    }

    public int getTotalTestCasesCount() {
        return totalTestCasesCount;
    }

    public void setTotalTestCasesCount(int totalTestCasesCount) {
        this.totalTestCasesCount = totalTestCasesCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
