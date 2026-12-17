package com.dsa.analyzer.execution;

import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.execution.dto.ExecutionResult;

public interface CodeExecutionEngine {

    ExecutionResult execute(ExecutionRequest request);
}
