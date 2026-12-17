package com.dsa.analyzer.submission;

import com.dsa.analyzer.analysis.AiAnalysis;
import com.dsa.analyzer.common.entity.BaseEntity;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.user.User;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "submissions")
public class Submission extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(nullable = false, length = 30)
    private String language = "CPP";

    @Column(name = "source_code", nullable = false, columnDefinition = "MEDIUMTEXT")
    private String sourceCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 35)
    private ExecutionStatus status = ExecutionStatus.INTERNAL_ERROR;

    @Column(name = "execution_time_ms")
    private Integer executionTimeMs;

    @Column(name = "memory_used_kb")
    private Integer memoryUsedKb;

    @Column(name = "passed_test_cases", nullable = false)
    private int passedTestCases = 0;

    @Column(name = "total_test_cases", nullable = false)
    private int totalTestCases = 0;

    @Column(name = "compile_output", columnDefinition = "MEDIUMTEXT")
    private String compileOutput;

    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @JsonManagedReference
    private List<SubmissionResult> results = new ArrayList<>();

    @OneToOne(mappedBy = "submission", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AiAnalysis aiAnalysis;

    public Submission() {
    }

    public Submission(Long id, User user, Problem problem, String language, String sourceCode,
                      ExecutionStatus status, Integer executionTimeMs, Integer memoryUsedKb,
                      int passedTestCases, int totalTestCases, String compileOutput,
                      List<SubmissionResult> results) {
        this.id = id;
        this.user = user;
        this.problem = problem;
        this.language = language != null ? language : "CPP";
        this.sourceCode = sourceCode;
        this.status = status;
        this.executionTimeMs = executionTimeMs;
        this.memoryUsedKb = memoryUsedKb;
        this.passedTestCases = passedTestCases;
        this.totalTestCases = totalTestCases;
        this.compileOutput = compileOutput;
        if (results != null) {
            this.results = results;
        }
    }

    public void addResult(SubmissionResult result) {
        results.add(result);
        result.setSubmission(this);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private User user;
        private Problem problem;
        private String language = "CPP";
        private String sourceCode;
        private ExecutionStatus status = ExecutionStatus.INTERNAL_ERROR;
        private Integer executionTimeMs;
        private Integer memoryUsedKb;
        private int passedTestCases = 0;
        private int totalTestCases = 0;
        private String compileOutput;
        private List<SubmissionResult> results = new ArrayList<>();

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder user(User user) {
            this.user = user;
            return this;
        }

        public Builder problem(Problem problem) {
            this.problem = problem;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public Builder sourceCode(String sourceCode) {
            this.sourceCode = sourceCode;
            return this;
        }

        public Builder status(ExecutionStatus status) {
            this.status = status;
            return this;
        }

        public Builder executionTimeMs(Integer executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
            return this;
        }

        public Builder memoryUsedKb(Integer memoryUsedKb) {
            this.memoryUsedKb = memoryUsedKb;
            return this;
        }

        public Builder passedTestCases(int passedTestCases) {
            this.passedTestCases = passedTestCases;
            return this;
        }

        public Builder totalTestCases(int totalTestCases) {
            this.totalTestCases = totalTestCases;
            return this;
        }

        public Builder compileOutput(String compileOutput) {
            this.compileOutput = compileOutput;
            return this;
        }

        public Builder results(List<SubmissionResult> results) {
            if (results != null) {
                this.results = results;
            }
            return this;
        }

        public Submission build() {
            return new Submission(id, user, problem, language, sourceCode, status, executionTimeMs, memoryUsedKb, passedTestCases, totalTestCases, compileOutput, results);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Problem getProblem() {
        return problem;
    }

    public void setProblem(Problem problem) {
        this.problem = problem;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }

    public Integer getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(Integer executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public Integer getMemoryUsedKb() {
        return memoryUsedKb;
    }

    public void setMemoryUsedKb(Integer memoryUsedKb) {
        this.memoryUsedKb = memoryUsedKb;
    }

    public int getPassedTestCases() {
        return passedTestCases;
    }

    public void setPassedTestCases(int passedTestCases) {
        this.passedTestCases = passedTestCases;
    }

    public int getTotalTestCases() {
        return totalTestCases;
    }

    public void setTotalTestCases(int totalTestCases) {
        this.totalTestCases = totalTestCases;
    }

    public String getCompileOutput() {
        return compileOutput;
    }

    public void setCompileOutput(String compileOutput) {
        this.compileOutput = compileOutput;
    }

    public List<SubmissionResult> getResults() {
        return results;
    }

    public void setResults(List<SubmissionResult> results) {
        this.results = results;
    }

    public AiAnalysis getAiAnalysis() {
        return aiAnalysis;
    }

    public void setAiAnalysis(AiAnalysis aiAnalysis) {
        this.aiAnalysis = aiAnalysis;
    }
}
