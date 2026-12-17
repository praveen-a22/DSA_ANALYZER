package com.dsa.analyzer.dashboard.dto;

import com.dsa.analyzer.problem.Difficulty;
import java.util.List;

public class SuggestedProblemDto {
    private Long id;
    private String title;
    private String slug;
    private Difficulty difficulty;
    private List<String> tags;

    public SuggestedProblemDto() {
    }

    public SuggestedProblemDto(Long id, String title, String slug, Difficulty difficulty, List<String> tags) {
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.difficulty = difficulty;
        this.tags = tags;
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

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
