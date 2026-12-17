package com.dsa.analyzer.execution.dto;

import com.dsa.analyzer.execution.ExecutionStatus;

public class ExecutionResult {

    private ExecutionStatus status;
    private boolean passed;
    private String stdout;
    private String stderr;
    private String compileOutput;
    private Integer timeMs;
    private Integer memoryKb;
    private String message;

    public ExecutionResult() {
    }

    public ExecutionResult(ExecutionStatus status, boolean passed, String stdout, String stderr,
                           String compileOutput, Integer timeMs, Integer memoryKb, String message) {
        this.status = status;
        this.passed = passed;
        this.stdout = stdout;
        this.stderr = stderr;
        this.compileOutput = compileOutput;
        this.timeMs = timeMs;
        this.memoryKb = memoryKb;
        this.message = message;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ExecutionStatus status;
        private boolean passed;
        private String stdout;
        private String stderr;
        private String compileOutput;
        private Integer timeMs;
        private Integer memoryKb;
        private String message;

        public Builder status(ExecutionStatus status) {
            this.status = status;
            return this;
        }

        public Builder passed(boolean passed) {
            this.passed = passed;
            return this;
        }

        public Builder stdout(String stdout) {
            this.stdout = stdout;
            return this;
        }

        public Builder stderr(String stderr) {
            this.stderr = stderr;
            return this;
        }

        public Builder compileOutput(String compileOutput) {
            this.compileOutput = compileOutput;
            return this;
        }

        public Builder timeMs(Integer timeMs) {
            this.timeMs = timeMs;
            return this;
        }

        public Builder memoryKb(Integer memoryKb) {
            this.memoryKb = memoryKb;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public ExecutionResult build() {
            return new ExecutionResult(status, passed, stdout, stderr, compileOutput, timeMs, memoryKb, message);
        }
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

    public String getStdout() {
        return stdout;
    }

    public void setStdout(String stdout) {
        this.stdout = stdout;
    }

    public String getStderr() {
        return stderr;
    }

    public void setStderr(String stderr) {
        this.stderr = stderr;
    }

    public String getCompileOutput() {
        return compileOutput;
    }

    public void setCompileOutput(String compileOutput) {
        this.compileOutput = compileOutput;
    }

    public Integer getTimeMs() {
        return timeMs;
    }

    public void setTimeMs(Integer timeMs) {
        this.timeMs = timeMs;
    }

    public Integer getMemoryKb() {
        return memoryKb;
    }

    public void setMemoryKb(Integer memoryKb) {
        this.memoryKb = memoryKb;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
