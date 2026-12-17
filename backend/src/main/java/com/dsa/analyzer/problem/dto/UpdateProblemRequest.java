package com.dsa.analyzer.problem.dto;

import com.dsa.analyzer.problem.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateProblemRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 255, message = "Title must be between 2 and 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty;

    private String tags;
    private String constraints;
    private int timeLimitMs = 2000;
    private int memoryLimitKb = 262144;

    public UpdateProblemRequest() {
    }

    public UpdateProblemRequest(String title, String description, Difficulty difficulty,
                                String tags, String constraints, int timeLimitMs, int memoryLimitKb) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.tags = tags;
        this.constraints = constraints;
        this.timeLimitMs = timeLimitMs > 0 ? timeLimitMs : 2000;
        this.memoryLimitKb = memoryLimitKb > 0 ? memoryLimitKb : 262144;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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
}
