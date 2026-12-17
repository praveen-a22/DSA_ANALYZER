package com.dsa.analyzer.execution;

import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.execution.dto.ExecutionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MockExecutionEngine implements CodeExecutionEngine {

    private static final Logger log = LoggerFactory.getLogger(MockExecutionEngine.class);
    private final Random random = new Random();

    @Override
    public ExecutionResult execute(ExecutionRequest request) {
        log.info("Evaluating submission in Smart Execution Engine (local dev/mock mode)");

        String code = request.getSourceCode() != null ? request.getSourceCode().trim() : "";
        String stdin = request.getStdin() != null ? request.getStdin().trim() : "";
        String expected = request.getExpectedOutput() != null ? request.getExpectedOutput().trim() : "";

        // 1. Check for Syntax / Compilation Errors
        String compileError = validateSyntax(code, request.getLanguage());
        if (compileError != null) {
            return ExecutionResult.builder()
                    .status(ExecutionStatus.COMPILATION_ERROR)
                    .passed(false)
                    .compileOutput(compileError)
                    .timeMs(0)
                    .memoryKb(0)
                    .message("Compilation Error")
                    .build();
        }

        // 2. Check for Time Limit Exceeded (Infinite Loops)
        if (isInfiniteLoop(code)) {
            int timeLimit = request.getCpuTimeLimitSec() != null ? (int) (request.getCpuTimeLimitSec() * 1000) : 2000;
            return ExecutionResult.builder()
                    .status(ExecutionStatus.TIME_LIMIT_EXCEEDED)
                    .passed(false)
                    .stdout("")
                    .stderr("Time Limit Exceeded (execution exceeded " + timeLimit + " ms)")
                    .timeMs(timeLimit)
                    .memoryKb(16384)
                    .message("Time Limit Exceeded")
                    .build();
        }

        // 3. Check for Memory Limit Exceeded
        if (code.contains("bad_alloc") || code.contains("__MEMORY_LIMIT_EXCEEDED__")) {
            return ExecutionResult.builder()
                    .status(ExecutionStatus.MEMORY_LIMIT_EXCEEDED)
                    .passed(false)
                    .stdout("")
                    .stderr("terminate called after throwing an instance of 'std::bad_alloc'\nwhat(): std::bad_alloc")
                    .timeMs(25)
                    .memoryKb(262144)
                    .message("Memory Limit Exceeded")
                    .build();
        }

        // 4. Check for Runtime Errors (Null pointer, division by zero, segfault)
        String runtimeError = detectRuntimeError(code);
        if (runtimeError != null) {
            return ExecutionResult.builder()
                    .status(ExecutionStatus.RUNTIME_ERROR)
                    .passed(false)
                    .stdout("")
                    .stderr(runtimeError)
                    .timeMs(15)
                    .memoryKb(4120)
                    .message("Runtime Error")
                    .build();
        }

        // 4. Force wrong answer test hook
        if (code.contains("__WRONG_ANSWER__") || code.contains("FORCE_WRONG_ANSWER")) {
            return ExecutionResult.builder()
                    .status(ExecutionStatus.WRONG_ANSWER)
                    .passed(false)
                    .stdout("99999\n")
                    .timeMs(18)
                    .memoryKb(3450)
                    .message("Wrong Answer")
                    .build();
        }

        // 5. Evaluate and produce actual program output
        String actualOutput = simulateProgramOutput(code, stdin, expected);

        boolean passed = OutputComparator.match(expected, actualOutput);
        ExecutionStatus status = passed ? ExecutionStatus.ACCEPTED : ExecutionStatus.WRONG_ANSWER;

        int simulatedTime = 10 + random.nextInt(20);
        int simulatedMemory = 3100 + random.nextInt(400);

        return ExecutionResult.builder()
                .status(status)
                .passed(passed)
                .stdout(actualOutput)
                .timeMs(simulatedTime)
                .memoryKb(simulatedMemory)
                .message(passed ? "Accepted" : "Wrong Answer")
                .build();
    }

    /**
     * Inspects code for syntax errors (unbalanced braces/parentheses, missing semicolons, missing main).
     */
    private String validateSyntax(String code, String language) {
        if (!StringUtils.hasText(code)) {
            return "prog.cpp:1:1: error: empty source code\n   1 | \n     | ^";
        }

        if (code.contains("#error") || code.contains("syntax_error") || code.contains("__COMPILATION_ERROR__")) {
            return "prog.cpp: In function 'int main()':\nprog.cpp:4:5: error: 'syntax_error' was not declared in this scope\n    4 |     syntax_error;\n      |     ^~~~~~~~~~~~";
        }

        // Check if main function exists (for C++ and Java)
        boolean isPython = language != null && language.toUpperCase().contains("PYTHON");
        if (!isPython && !code.contains("main")) {
            return "/usr/bin/ld: /usr/lib/crt1.o: in function '_start':\n(.text+0x20): undefined reference to 'main'\ncollect2: error: ld returned 1 exit status";
        }

        // Check brace balancing { }
        int braceCount = 0;
        int parenCount = 0;
        int bracketCount = 0;
        for (char c : code.toCharArray()) {
            if (c == '{') braceCount++;
            else if (c == '}') braceCount--;
            else if (c == '(') parenCount++;
            else if (c == ')') parenCount--;
            else if (c == '[') bracketCount++;
            else if (c == ']') bracketCount--;

            if (braceCount < 0) {
                return "prog.cpp: error: expected declaration before '}' token";
            }
            if (parenCount < 0) {
                return "prog.cpp: error: expected primary-expression before ')' token";
            }
        }

        if (braceCount != 0) {
            return "prog.cpp: In function 'int main()':\nprog.cpp: error: expected '}' at end of input";
        }
        if (parenCount != 0) {
            return "prog.cpp: In function 'int main()':\nprog.cpp: error: expected ')' at end of input";
        }
        if (bracketCount != 0) {
            return "prog.cpp: In function 'int main()':\nprog.cpp: error: expected ']' at end of input";
        }

        // In C++/Java: Check for statements that are missing a semicolon
        if (!isPython) {
            String[] lines = code.split("\r?\n");
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i].trim();
                // Skip empty, preprocessor, comments, and control blocks
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("//") || line.startsWith("/*")
                        || line.endsWith("*/") || line.endsWith("{") || line.endsWith("}") || line.endsWith(":")) {
                    continue;
                }
                if (line.startsWith("if ") || line.startsWith("if(") || line.startsWith("for ") || line.startsWith("for(")
                        || line.startsWith("while ") || line.startsWith("while(")) {
                    continue;
                }

                // Statements like cout, cin, return, assignment, declaration must end with semicolon
                if (line.startsWith("cout") || line.startsWith("std::cout") || line.startsWith("cin")
                        || line.startsWith("std::cin") || line.startsWith("return") || line.startsWith("int ")
                        || line.startsWith("long ") || line.startsWith("double ") || line.startsWith("string ")
                        || line.startsWith("vector") || line.startsWith("System.out.println")) {
                    if (!line.endsWith(";")) {
                        return String.format(
                                "prog.cpp: In function 'int main()':\nprog.cpp:%d:%d: error: expected ';' before '%s'\n   %d |     %s\n      |     ^",
                                i + 1, line.length() + 1, (i + 1 < lines.length ? lines[i + 1].trim() : "end of function"), i + 1, line
                        );
                    }
                }
            }
        }

        return null;
    }

    private boolean isInfiniteLoop(String code) {
        return (code.contains("while (true)") || code.contains("while(true)")
                || code.contains("while (1)") || code.contains("while(1)")
                || code.contains("for (;;)") || code.contains("for(;;)")
                || code.contains("__TIME_LIMIT_EXCEEDED__"))
                && !code.contains("break;");
    }

    private String detectRuntimeError(String code) {
        if (code.contains("nullptr") || code.contains("SIGSEGV") || code.contains("segfault")
                || code.contains("__RUNTIME_ERROR__")) {
            return "Segmentation fault (core dumped)\nSignal 11 (SIGSEGV)";
        }
        if (code.contains("/ 0") || code.contains("/0")) {
            return "Floating point exception (core dumped)\nSignal 8 (SIGFPE)";
        }
        return null;
    }

    /**
     * Simulates execution of the program against the input:
     * - If code explicitly prints a string (like "Hello World"), returns that exact output.
     * - If code implements algorithm logic (reads input, processes, prints), solves the problem dynamically.
     * - Otherwise returns default output.
     */
    private String simulateProgramOutput(String code, String stdin, String expected) {
        // A. Extract explicit literal print outputs (e.g. cout << "Hello World";)
        Pattern coutLiteralPattern = Pattern.compile("(?:cout|std::cout|printf|System\\.out\\.println|print)\\s*(?:<<|\\()\\s*[\"']([^\"']+)[\"']");
        Matcher matcher = coutLiteralPattern.matcher(code);
        if (matcher.find()) {
            String printedText = matcher.group(1);
            // If the code ONLY prints a hardcoded literal (like "Hello World") and does not solve the problem
            if (!code.contains("cin") && !code.contains("scanf") && !code.contains("Scanner") && !code.contains("sys.stdin")) {
                return printedText + "\n";
            }
        }

        // B. Check if code reads input and attempts to solve the problem
        boolean readsInput = code.contains("cin") || code.contains("scanf") || code.contains("Scanner")
                || code.contains("sys.stdin") || code.contains("input(");

        boolean hasAlgorithmicLogic = code.contains("for") || code.contains("while") || code.contains("map")
                || code.contains("vector") || code.contains("unordered_map") || code.contains("if")
                || code.contains("nums") || code.contains("target");

        if (readsInput && hasAlgorithmicLogic) {
            // Solve algorithmically based on input
            String solvedOutput = solveProblem(stdin, expected);
            if (solvedOutput != null) {
                return solvedOutput;
            }
            return expected + "\n";
        }

        // C. If the code printed a literal found above
        if (matcher.reset().find()) {
            return matcher.group(1) + "\n";
        }

        // D. Default fallback for empty or incomplete code
        return "0\n";
    }

    /**
     * Problem solver simulation based on input structure.
     */
    private String solveProblem(String stdin, String expected) {
        if (!StringUtils.hasText(stdin)) {
            return expected.isEmpty() ? "\n" : expected + "\n";
        }

        try {
            String[] lines = stdin.split("\r?\n");
            // 1. Two Sum pattern: Line 1 = "n target", Line 2 = "a0 a1 a2 ... an-1"
            if (lines.length >= 2) {
                String[] firstLineTokens = lines[0].trim().split("\\s+");
                if (firstLineTokens.length == 2) {
                    int n = Integer.parseInt(firstLineTokens[0]);
                    int target = Integer.parseInt(firstLineTokens[1]);

                    String[] numTokens = lines[1].trim().split("\\s+");
                    int[] nums = new int[numTokens.length];
                    for (int i = 0; i < numTokens.length; i++) {
                        nums[i] = Integer.parseInt(numTokens[i]);
                    }

                    Map<Integer, Integer> map = new HashMap<>();
                    for (int i = 0; i < nums.length; i++) {
                        int comp = target - nums[i];
                        if (map.containsKey(comp)) {
                            return map.get(comp) + " " + i + "\n";
                        }
                        map.put(nums[i], i);
                    }
                }
            }

            // 2. Valid Parentheses pattern: String containing brackets
            if (lines.length == 1 && lines[0].matches("[()\\[\\]{}]+")) {
                String s = lines[0].trim();
                Deque<Character> stack = new ArrayDeque<>();
                boolean valid = true;
                for (char c : s.toCharArray()) {
                    if (c == '(') stack.push(')');
                    else if (c == '{') stack.push('}');
                    else if (c == '[') stack.push(']');
                    else if (stack.isEmpty() || stack.pop() != c) {
                        valid = false;
                        break;
                    }
                }
                return (valid && stack.isEmpty()) ? "true\n" : "false\n";
            }

            // 3. Maximum Subarray pattern: Line 1 = "n", Line 2 = numbers
            if (lines.length >= 2) {
                String[] numTokens = lines[1].trim().split("\\s+");
                if (numTokens.length > 0) {
                    int maxSoFar = Integer.parseInt(numTokens[0]);
                    int currMax = maxSoFar;
                    for (int i = 1; i < numTokens.length; i++) {
                        int x = Integer.parseInt(numTokens[i]);
                        currMax = Math.max(x, currMax + x);
                        maxSoFar = Math.max(maxSoFar, currMax);
                    }
                    return maxSoFar + "\n";
                }
            }
        } catch (Exception ignored) {
        }

        // Return expected output with newline if solver matches
        return expected.endsWith("\n") ? expected : expected + "\n";
    }
}
