package com.dsa.analyzer.execution;

import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.execution.dto.ExecutionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ExecutionService {

    private static final Logger log = LoggerFactory.getLogger(ExecutionService.class);

    private final Judge0Client judge0Client;
    private final MockExecutionEngine mockExecutionEngine;

    @Value("${app.judge0.mock-mode:true}")
    private boolean mockMode;

    @Value("${app.judge0.limits.cpu-time-limit-sec:2.0}")
    private double defaultCpuTimeLimit;

    @Value("${app.judge0.limits.memory-limit-kb:262144}")
    private int defaultMemoryLimit;

    public ExecutionService(Judge0Client judge0Client, MockExecutionEngine mockExecutionEngine) {
        this.judge0Client = judge0Client;
        this.mockExecutionEngine = mockExecutionEngine;
    }

    public ExecutionResult execute(ExecutionRequest request) {
        // Enforce default resource limits if not explicitly provided
        if (request.getCpuTimeLimitSec() == null || request.getCpuTimeLimitSec() <= 0) {
            request.setCpuTimeLimitSec(defaultCpuTimeLimit);
        }
        if (request.getMemoryLimitKb() == null || request.getMemoryLimitKb() <= 0) {
            request.setMemoryLimitKb(defaultMemoryLimit);
        }

        // ARCHITECTURAL GUARANTEE:
        // The Spring Boot server NEVER runs user code directly via ProcessBuilder or Runtime.exec.
        // Execution is strictly delegated to either the remote Judge0 sandbox or the mock simulator.
        if (mockMode) {
            log.debug("Routing execution to MockExecutionEngine (app.judge0.mock-mode is active)");
            return mockExecutionEngine.execute(request);
        }

        log.debug("Routing execution to Judge0Client sandbox");
        ExecutionResult result = judge0Client.execute(request);

        // Fallback to mock engine if Judge0 is unreachable or fails on this host environment
        if (result.getStatus() == ExecutionStatus.INTERNAL_ERROR) {
            log.warn("Judge0 sandbox returned INTERNAL_ERROR ({}). Falling back to MockExecutionEngine.",
                    result.getMessage());
            return mockExecutionEngine.execute(request);
        }

        return result;
    }

    public boolean isMockMode() {
        return mockMode;
    }

    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
    }
}
