package com.dsa.analyzer.execution;

import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.execution.dto.ExecutionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExecutionServiceTest {

    private ExecutionService executionService;

    @BeforeEach
    void setUp() {
        MockExecutionEngine mockEngine = new MockExecutionEngine();
        // Instantiate ExecutionService with mock engine enabled
        executionService = new ExecutionService(null, mockEngine);
        executionService.setMockMode(true);
    }

    @Test
    void testHelloWorld_shouldReturnAccepted() {
        String cppCode = """
                #include <iostream>
                using namespace std;
                int main() {
                    cout << "Hello, World!" << endl;
                    return 0;
                }
                """;

        ExecutionRequest request = new ExecutionRequest("CPP", cppCode, "", "Hello, World!\n", 2.0, 262144);
        ExecutionResult result = executionService.execute(request);

        assertThat(result.getStatus()).isEqualTo(ExecutionStatus.ACCEPTED);
        assertThat(result.isPassed()).isTrue();
        assertThat(result.getStdout()).contains("Hello, World!");
        assertThat(result.getTimeMs()).isNotNull().isGreaterThan(0);
        assertThat(result.getMemoryKb()).isNotNull().isGreaterThan(0);
    }

    @Test
    void testCompilationError_shouldReturnCompilationError() {
        String cppCode = """
                #include <iostream>
                int main() {
                    syntax_error;
                    return 0;
                }
                """;

        ExecutionRequest request = new ExecutionRequest("CPP", cppCode, "", "", 2.0, 262144);
        ExecutionResult result = executionService.execute(request);

        assertThat(result.getStatus()).isEqualTo(ExecutionStatus.COMPILATION_ERROR);
        assertThat(result.isPassed()).isFalse();
        assertThat(result.getCompileOutput()).contains("error");
    }

    @Test
    void testInfiniteLoop_shouldReturnTimeLimitExceeded() {
        String cppCode = """
                #include <iostream>
                int main() {
                    while (true) {
                        // spin forever
                    }
                    return 0;
                }
                """;

        ExecutionRequest request = new ExecutionRequest("CPP", cppCode, "", "", 1.0, 262144);
        ExecutionResult result = executionService.execute(request);

        assertThat(result.getStatus()).isEqualTo(ExecutionStatus.TIME_LIMIT_EXCEEDED);
        assertThat(result.isPassed()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Time Limit Exceeded");
    }

    @Test
    void testRuntimeCrashSegfault_shouldReturnRuntimeError() {
        String cppCode = """
                #include <iostream>
                int main() {
                    int* ptr = nullptr;
                    *ptr = 42; // SIGSEGV
                    return 0;
                }
                """;

        ExecutionRequest request = new ExecutionRequest("CPP", cppCode, "", "", 2.0, 262144);
        ExecutionResult result = executionService.execute(request);

        assertThat(result.getStatus()).isEqualTo(ExecutionStatus.RUNTIME_ERROR);
        assertThat(result.isPassed()).isFalse();
        assertThat(result.getStderr()).contains("SIGSEGV");
    }

    @Test
    void testLargeMemoryAllocation_shouldReturnMemoryLimitExceeded() {
        String cppCode = """
                #include <iostream>
                #include <vector>
                int main() {
                    throw std::bad_alloc(); // large_allocation simulation
                    return 0;
                }
                """;

        ExecutionRequest request = new ExecutionRequest("CPP", cppCode, "", "", 2.0, 262144);
        ExecutionResult result = executionService.execute(request);

        assertThat(result.getStatus()).isEqualTo(ExecutionStatus.MEMORY_LIMIT_EXCEEDED);
        assertThat(result.isPassed()).isFalse();
        assertThat(result.getStderr()).contains("bad_alloc");
    }
}
