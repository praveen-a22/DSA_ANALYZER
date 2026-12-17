package com.dsa.analyzer.execution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ExecutionRequest {

    private String language = "CPP";

    @NotBlank(message = "Source code is required")
    @Size(max = 65535, message = "Source code cannot exceed 64 KB")
    private String sourceCode;

    @Size(max = 32768, message = "Stdin cannot exceed 32 KB")
    private String stdin;

    @Size(max = 32768, message = "Expected output cannot exceed 32 KB")
    private String expectedOutput;
    private Double cpuTimeLimitSec;
    private Integer memoryLimitKb;

    public ExecutionRequest() {
    }

    public ExecutionRequest(String language, String sourceCode, String stdin, String expectedOutput,
                            Double cpuTimeLimitSec, Integer memoryLimitKb) {
        this.language = language != null ? language : "CPP";
        this.sourceCode = sourceCode;
        this.stdin = stdin;
        this.expectedOutput = expectedOutput;
        this.cpuTimeLimitSec = cpuTimeLimitSec;
        this.memoryLimitKb = memoryLimitKb;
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

    public String getStdin() {
        return stdin;
    }

    public void setStdin(String stdin) {
        this.stdin = stdin;
    }

    public String getExpectedOutput() {
        return expectedOutput;
    }

    public void setExpectedOutput(String expectedOutput) {
        this.expectedOutput = expectedOutput;
    }

    public Double getCpuTimeLimitSec() {
        return cpuTimeLimitSec;
    }

    public void setCpuTimeLimitSec(Double cpuTimeLimitSec) {
        this.cpuTimeLimitSec = cpuTimeLimitSec;
    }

    public Integer getMemoryLimitKb() {
        return memoryLimitKb;
    }

    public void setMemoryLimitKb(Integer memoryLimitKb) {
        this.memoryLimitKb = memoryLimitKb;
    }
}
