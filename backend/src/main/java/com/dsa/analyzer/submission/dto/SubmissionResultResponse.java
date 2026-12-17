package com.dsa.analyzer.submission.dto;

import com.dsa.analyzer.execution.ExecutionStatus;

public class SubmissionResultResponse {

    private Long id;
    private Long testCaseId;
    private int orderIndex;
    private ExecutionStatus status;
    private boolean passed;
    private Integer executionTimeMs;
    private Integer memoryUsedKb;
    private boolean isSample;
    private boolean isHidden;
    private String input;
    private String expectedOutput;
    private String actualOutput;
    private String stderr;

    public SubmissionResultResponse() {
    }

    public SubmissionResultResponse(Long id, Long testCaseId, int orderIndex, ExecutionStatus status,
                                    boolean passed, Integer executionTimeMs, Integer memoryUsedKb,
                                    boolean isSample, boolean isHidden, String input,
                                    String expectedOutput, String actualOutput, String stderr) {
        this.id = id;
        this.testCaseId = testCaseId;
        this.orderIndex = orderIndex;
        this.status = status;
        this.passed = passed;
        this.executionTimeMs = executionTimeMs;
        this.memoryUsedKb = memoryUsedKb;
        this.isSample = isSample;
        this.isHidden = isHidden;
        this.input = input;
        this.expectedOutput = expectedOutput;
        this.actualOutput = actualOutput;
        this.stderr = stderr;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Long testCaseId;
        private int orderIndex;
        private ExecutionStatus status;
        private boolean passed;
        private Integer executionTimeMs;
        private Integer memoryUsedKb;
        private boolean isSample;
        private boolean isHidden;
        private String input;
        private String expectedOutput;
        private String actualOutput;
        private String stderr;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder testCaseId(Long testCaseId) {
            this.testCaseId = testCaseId;
            return this;
        }

        public Builder orderIndex(int orderIndex) {
            this.orderIndex = orderIndex;
            return this;
        }

        public Builder status(ExecutionStatus status) {
            this.status = status;
            return this;
        }

        public Builder passed(boolean passed) {
            this.passed = passed;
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

        public Builder isSample(boolean isSample) {
            this.isSample = isSample;
            return this;
        }

        public Builder isHidden(boolean isHidden) {
            this.isHidden = isHidden;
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

        public Builder actualOutput(String actualOutput) {
            this.actualOutput = actualOutput;
            return this;
        }

        public Builder stderr(String stderr) {
            this.stderr = stderr;
            return this;
        }

        public SubmissionResultResponse build() {
            return new SubmissionResultResponse(id, testCaseId, orderIndex, status, passed, executionTimeMs, memoryUsedKb, isSample, isHidden, input, expectedOutput, actualOutput, stderr);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(Long testCaseId) {
        this.testCaseId = testCaseId;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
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

    public String getActualOutput() {
        return actualOutput;
    }

    public void setActualOutput(String actualOutput) {
        this.actualOutput = actualOutput;
    }

    public String getStderr() {
        return stderr;
    }

    public void setStderr(String stderr) {
        this.stderr = stderr;
    }
}
