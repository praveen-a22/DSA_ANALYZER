package com.dsa.analyzer.execution.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Judge0SubmissionRequest {

    @JsonProperty("source_code")
    private String sourceCode;

    @JsonProperty("language_id")
    private Integer languageId;

    @JsonProperty("stdin")
    private String stdin;

    @JsonProperty("expected_output")
    private String expectedOutput;

    @JsonProperty("cpu_time_limit")
    private Double cpuTimeLimit;

    @JsonProperty("cpu_extra_time")
    private Double cpuExtraTime;

    @JsonProperty("wall_time_limit")
    private Double wallTimeLimit;

    @JsonProperty("memory_limit")
    private Integer memoryLimit;

    @JsonProperty("max_file_size")
    private Integer maxFileSize;

    @JsonProperty("stack_limit")
    private Integer stackLimit = 64000;

    @JsonProperty("enable_per_process_and_thread_time_limit")
    private Boolean enablePerProcessAndThreadTimeLimit = true;

    @JsonProperty("enable_per_process_and_thread_memory_limit")
    private Boolean enablePerProcessAndThreadMemoryLimit = true;

    public Judge0SubmissionRequest() {
    }

    public Judge0SubmissionRequest(String sourceCode, Integer languageId, String stdin,
                                  String expectedOutput, Double cpuTimeLimit, Double cpuExtraTime,
                                  Double wallTimeLimit, Integer memoryLimit, Integer maxFileSize) {
        this.sourceCode = sourceCode;
        this.languageId = languageId;
        this.stdin = stdin;
        this.expectedOutput = expectedOutput;
        this.cpuTimeLimit = cpuTimeLimit;
        this.cpuExtraTime = cpuExtraTime;
        this.wallTimeLimit = wallTimeLimit;
        this.memoryLimit = memoryLimit;
        this.maxFileSize = maxFileSize;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Integer getLanguageId() {
        return languageId;
    }

    public void setLanguageId(Integer languageId) {
        this.languageId = languageId;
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

    public Double getCpuTimeLimit() {
        return cpuTimeLimit;
    }

    public void setCpuTimeLimit(Double cpuTimeLimit) {
        this.cpuTimeLimit = cpuTimeLimit;
    }

    public Double getCpuExtraTime() {
        return cpuExtraTime;
    }

    public void setCpuExtraTime(Double cpuExtraTime) {
        this.cpuExtraTime = cpuExtraTime;
    }

    public Double getWallTimeLimit() {
        return wallTimeLimit;
    }

    public void setWallTimeLimit(Double wallTimeLimit) {
        this.wallTimeLimit = wallTimeLimit;
    }

    public Integer getMemoryLimit() {
        return memoryLimit;
    }

    public void setMemoryLimit(Integer memoryLimit) {
        this.memoryLimit = memoryLimit;
    }

    public Integer getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(Integer maxFileSize) {
        this.maxFileSize = maxFileSize;
    }
}
