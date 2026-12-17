package com.dsa.analyzer.execution;

import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.execution.dto.ExecutionResult;
import com.dsa.analyzer.execution.dto.Judge0SubmissionRequest;
import com.dsa.analyzer.execution.dto.Judge0SubmissionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
public class Judge0Client implements CodeExecutionEngine {

    private static final Logger log = LoggerFactory.getLogger(Judge0Client.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String apiHost;

    public Judge0Client(
            @Value("${app.judge0.base-url:http://localhost:2358}") String baseUrl,
            @Value("${app.judge0.api-key:}") String apiKey,
            @Value("${app.judge0.api-host:}") String apiHost,
            @Value("${app.judge0.connect-timeout-ms:5000}") int connectTimeout,
            @Value("${app.judge0.read-timeout-ms:15000}") int readTimeout) {

        this.apiKey = apiKey;
        this.apiHost = apiHost;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public ExecutionResult execute(ExecutionRequest request) {
        SupportedLanguage language = SupportedLanguage.fromString(request.getLanguage());

        Judge0SubmissionRequest judge0Request = new Judge0SubmissionRequest(
                Base64Utils.encode(request.getSourceCode()),
                language.getJudge0Id(),
                Base64Utils.encode(request.getStdin()),
                Base64Utils.encode(request.getExpectedOutput()),
                request.getCpuTimeLimitSec() != null ? request.getCpuTimeLimitSec() : 2.0,
                1.0, // extra CPU time
                5.0, // wall time limit
                request.getMemoryLimitKb() != null ? request.getMemoryLimitKb() : 262144,
                131072 // max file size
        );

        try {
            Judge0SubmissionResponse response = restClient.post()
                    .uri("/submissions?base64_encoded=true&wait=true")
                    .contentType(MediaType.APPLICATION_JSON)
                    .headers(headers -> {
                        if (StringUtils.hasText(apiKey)) {
                            headers.set("X-RapidAPI-Key", apiKey);
                            headers.set("X-Auth-Token", apiKey);
                        }
                        if (StringUtils.hasText(apiHost)) {
                            headers.set("X-RapidAPI-Host", apiHost);
                        }
                    })
                    .body(judge0Request)
                    .retrieve()
                    .body(Judge0SubmissionResponse.class);

            return mapJudge0Response(response, request.getExpectedOutput());
        } catch (Exception e) {
            log.error("Failed to execute code via Judge0 REST API: {}", e.getMessage(), e);
            return ExecutionResult.builder()
                    .status(ExecutionStatus.INTERNAL_ERROR)
                    .passed(false)
                    .message("Sandbox execution failed: " + e.getMessage())
                    .build();
        }
    }

    private ExecutionResult mapJudge0Response(Judge0SubmissionResponse response, String expectedOutput) {
        if (response == null || response.getStatus() == null) {
            return ExecutionResult.builder()
                    .status(ExecutionStatus.INTERNAL_ERROR)
                    .passed(false)
                    .message("Received empty response from sandbox")
                    .build();
        }

        String decodedStdout = Base64Utils.decode(response.getStdout());
        String decodedStderr = Base64Utils.decode(response.getStderr());
        String decodedCompile = Base64Utils.decode(response.getCompileOutput());
        String decodedMessage = Base64Utils.decode(response.getMessage());

        Integer timeMs = null;
        if (StringUtils.hasText(response.getTime())) {
            try {
                timeMs = (int) (Double.parseDouble(response.getTime()) * 1000);
            } catch (NumberFormatException ignored) {
            }
        }

        Integer memoryKb = response.getMemory() != null ? response.getMemory().intValue() : null;

        int statusId = response.getStatus().getId() != null ? response.getStatus().getId() : 13;
        ExecutionStatus status;
        boolean passed = false;

        switch (statusId) {
            case 3: // Accepted by Judge0 (matches expected_output if provided)
                if (StringUtils.hasText(expectedOutput)) {
                    passed = OutputComparator.match(expectedOutput, decodedStdout);
                    status = passed ? ExecutionStatus.ACCEPTED : ExecutionStatus.WRONG_ANSWER;
                } else {
                    passed = true;
                    status = ExecutionStatus.ACCEPTED;
                }
                break;
            case 4: // Wrong Answer
                status = ExecutionStatus.WRONG_ANSWER;
                break;
            case 5: // Time Limit Exceeded
                status = ExecutionStatus.TIME_LIMIT_EXCEEDED;
                break;
            case 6: // Compilation Error
                status = ExecutionStatus.COMPILATION_ERROR;
                break;
            case 7: // Runtime Error (SIGSEGV)
            case 8: // Runtime Error (SIGXFSZ)
            case 9: // Runtime Error (SIGFPE)
            case 10: // Runtime Error (SIGABRT)
            case 11: // Runtime Error (NZEC)
            case 12: // Runtime Error (Other)
                status = ExecutionStatus.RUNTIME_ERROR;
                break;
            default:
                status = ExecutionStatus.INTERNAL_ERROR;
                break;
        }

        return ExecutionResult.builder()
                .status(status)
                .passed(passed)
                .stdout(decodedStdout)
                .stderr(decodedStderr)
                .compileOutput(decodedCompile)
                .timeMs(timeMs)
                .memoryKb(memoryKb)
                .message(decodedMessage != null ? decodedMessage : response.getStatus().getDescription())
                .build();
    }
}
