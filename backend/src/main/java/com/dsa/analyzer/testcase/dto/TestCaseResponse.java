package com.dsa.analyzer.testcase.dto;

import com.dsa.analyzer.testcase.TestCase;

public class TestCaseResponse {

    private Long id;
    private String input;
    private String expectedOutput;
    private boolean isSample;
    private boolean isHidden;
    private int orderIndex;

    public TestCaseResponse() {
    }

    public TestCaseResponse(Long id, String input, String expectedOutput, boolean isSample, boolean isHidden, int orderIndex) {
        this.id = id;
        this.input = input;
        this.expectedOutput = expectedOutput;
        this.isSample = isSample;
        this.isHidden = isHidden;
        this.orderIndex = orderIndex;
    }

    public static TestCaseResponse fromTestCase(TestCase tc) {
        if (tc == null) return null;
        return new TestCaseResponse(
                tc.getId(),
                tc.getInput(),
                tc.getExpectedOutput(),
                tc.isSample(),
                tc.isHidden(),
                tc.getOrderIndex()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
