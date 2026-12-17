package com.dsa.analyzer.testcase;

import com.dsa.analyzer.problem.Problem;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "test_cases")
public class TestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    @JsonBackReference
    private Problem problem;

    @Column(nullable = false, columnDefinition = "MEDIUMTEXT")
    private String input;

    @Column(name = "expected_output", nullable = false, columnDefinition = "MEDIUMTEXT")
    private String expectedOutput;

    @Column(name = "is_sample", nullable = false)
    private boolean isSample = false;

    @Column(name = "is_hidden", nullable = false)
    private boolean isHidden = true;

    @Column(name = "order_index", nullable = false)
    private int orderIndex = 0;

    public TestCase() {
    }

    public TestCase(Long id, Problem problem, String input, String expectedOutput, boolean isSample, boolean isHidden, int orderIndex) {
        this.id = id;
        this.problem = problem;
        this.input = input;
        this.expectedOutput = expectedOutput;
        this.isSample = isSample;
        this.isHidden = isHidden;
        this.orderIndex = orderIndex;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Problem problem;
        private String input;
        private String expectedOutput;
        private boolean isSample = false;
        private boolean isHidden = true;
        private int orderIndex = 0;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder problem(Problem problem) {
            this.problem = problem;
            return this;
        }

        public Builder input(String input) {
            this.input = input;
            return this;
        }

        public Builder expectedOutput(String expectedOutput) {
            this.expectedOutput = expectedOutput;
            return this;
        }

        public Builder isSample(boolean isSample) {
            this.isSample = isSample;
            return this;
        }

        public Builder isHidden(boolean isHidden) {
            this.isHidden = isHidden;
            return this;
        }

        public Builder orderIndex(int orderIndex) {
            this.orderIndex = orderIndex;
            return this;
        }

        public TestCase build() {
            return new TestCase(id, problem, input, expectedOutput, isSample, isHidden, orderIndex);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Problem getProblem() {
        return problem;
    }

    public void setProblem(Problem problem) {
        this.problem = problem;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public String getExpectedOutput() {
        return expectedOutput;
    }

    public void setExpectedOutput(String expectedOutput) {
        this.expectedOutput = expectedOutput;
    }

    public boolean isSample() {
        return isSample;
    }

    public void setSample(boolean sample) {
        isSample = sample;
    }

    public boolean isHidden() {
        return isHidden;
    }

    public void setHidden(boolean hidden) {
        isHidden = hidden;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }
}
