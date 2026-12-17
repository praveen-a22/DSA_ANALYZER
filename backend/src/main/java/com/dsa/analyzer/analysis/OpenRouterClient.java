package com.dsa.analyzer.analysis;

import com.dsa.analyzer.analysis.dto.AnalysisParsedResult;
import com.dsa.analyzer.analysis.dto.OpenRouterRequest;
import com.dsa.analyzer.analysis.dto.OpenRouterResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class OpenRouterClient {

    private static final Logger log = LoggerFactory.getLogger(OpenRouterClient.class);

    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final boolean mockMode;
    private final int timeoutMs;
    private final String siteUrl;
    private final String siteName;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OpenRouterClient(
            @Value("${app.openrouter.base-url:https://openrouter.ai/api/v1}") String baseUrl,
            @Value("${app.openrouter.api-key:}") String apiKey,
            @Value("${app.openrouter.model:meta-llama/llama-3.2-3b-instruct:free}") String model,
            @Value("${app.openrouter.mock-mode:true}") boolean mockMode,
            @Value("${app.openrouter.timeout-ms:45000}") int timeoutMs,
            @Value("${app.openrouter.site-url:http://localhost:5173}") String siteUrl,
            @Value("${app.openrouter.site-name:DSA Analyzer}") String siteName,
            ObjectMapper objectMapper) {

        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.mockMode = mockMode;
        this.timeoutMs = timeoutMs;
        this.siteUrl = siteUrl;
        this.siteName = siteName;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(timeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(timeoutMs));

        RestClient.Builder builder = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("HTTP-Referer", siteUrl)
                .defaultHeader("X-Title", siteName);

        if (StringUtils.hasText(apiKey)) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
        }

        this.restClient = builder.build();
    }

    public AnalysisParsedResult analyze(String systemPrompt, String userPrompt, boolean isAccepted) {
        if (mockMode || !StringUtils.hasText(apiKey)) {
            log.info("Generating AI Analysis using MOCK engine (OPENROUTER_MOCK_MODE=true or no API key set)");
            return generateMockAnalysis(isAccepted);
        }

        log.info("Sending AI Analysis request to OpenRouter API (model: {})", model);

        List<OpenRouterRequest.Message> messages = new ArrayList<>();
        messages.add(new OpenRouterRequest.Message("system", systemPrompt));
        messages.add(new OpenRouterRequest.Message("user", userPrompt));

        OpenRouterRequest request = new OpenRouterRequest(model, messages, 0.2);

        try {
            OpenRouterResponse response = restClient.post()
                    .uri("/chat/completions")
                    .body(request)
                    .retrieve()
                    .body(OpenRouterResponse.class);

            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                String rawContent = response.getChoices().get(0).getMessage().getContent();
                AnalysisParsedResult parsed = parseAndCleanJson(rawContent);
                if (parsed != null) {
                    return parsed;
                }

                // Retry once on malformed output
                log.warn("Model output was not valid JSON on attempt 1. Sending one-shot retry request...");
                messages.add(new OpenRouterRequest.Message("assistant", rawContent));
                messages.add(new OpenRouterRequest.Message("user",
                        "Your previous response was not strictly valid JSON. Return ONLY the JSON object with the requested keys, with no markdown fences and no extra text."));

                OpenRouterRequest retryRequest = new OpenRouterRequest(model, messages, 0.1);
                OpenRouterResponse retryResponse = restClient.post()
                        .uri("/chat/completions")
                        .body(retryRequest)
                        .retrieve()
                        .body(OpenRouterResponse.class);

                if (retryResponse != null && retryResponse.getChoices() != null && !retryResponse.getChoices().isEmpty()) {
                    String retryRaw = retryResponse.getChoices().get(0).getMessage().getContent();
                    AnalysisParsedResult retryParsed = parseAndCleanJson(retryRaw);
                    if (retryParsed != null) {
                        return retryParsed;
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Failed to fetch or parse response from OpenRouter API: {}", ex.getMessage(), ex);
        }

        // Graceful fallback if OpenRouter API fails or returns non-parseable output
        log.warn("Falling back to graceful diagnostic response after failed OpenRouter request");
        return generateFallbackAnalysis(isAccepted);
    }

    public AnalysisParsedResult parseAndCleanJson(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }

        try {
            String cleaned = raw.trim();

            // 1. Strip markdown code fences (```json ... ``` or ``` ... ```)
            if (cleaned.startsWith("```")) {
                cleaned = cleaned.replaceAll("^```(?:json)?\\s*", "");
                cleaned = cleaned.replaceAll("\\s*```$", "");
                cleaned = cleaned.trim();
            }

            // 2. Extract substring between first '{' and last '}'
            int firstBrace = cleaned.indexOf('{');
            int lastBrace = cleaned.lastIndexOf('}');
            if (firstBrace >= 0 && lastBrace > firstBrace) {
                cleaned = cleaned.substring(firstBrace, lastBrace + 1);
            }

            return objectMapper.readValue(cleaned, AnalysisParsedResult.class);
        } catch (Exception ex) {
            log.debug("JSON parsing failed on raw content: {}", ex.getMessage());
            return null;
        }
    }

    public String getModel() {
        return model;
    }

    public boolean isMockMode() {
        return mockMode;
    }

    private AnalysisParsedResult generateMockAnalysis(boolean isAccepted) {
        if (isAccepted) {
            return new AnalysisParsedResult(
                    "Solution is optimal and fully accepted across all test cases.",
                    "Your solution efficiently traverses the elements and terminates within the problem's time constraints. Memory usage is well within bounds.",
                    "All test cases passed. No runtime, logical, or boundary errors were encountered.",
                    "// Your solution is optimal!\n// No code modification needed.",
                    "Using a single-pass hash map or two-pointer technique achieves optimal linear time complexity.",
                    "O(n)",
                    "O(1)",
                    Arrays.asList(
                            "Consider edge cases where input array has minimum allowed size (e.g., n = 1 or 2).",
                            "Look into bitwise tricks or in-place swapping if you wish to eliminate auxiliary space."
                    )
            );
        }

        return new AnalysisParsedResult(
                "Potential off-by-one boundary flaw or incorrect edge-case handling.",
                "The loop condition does not properly handle the last element or boundary cases, causing the algorithm to produce an unexpected output on edge inputs.",
                "Failed on the first visible test case because the returned value did not match the expected output. An unhandled index bound or empty state caused discrepancy.",
                """
                #include <iostream>
                #include <vector>
                #include <unordered_map>
                
                using namespace std;
                
                int main() {
                    ios_base::sync_with_stdio(false);
                    cin.tie(NULL);
                    
                    // Fixed approach: store visited values to achieve O(n) lookup
                    int a, b;
                    if (cin >> a >> b) {
                        cout << (a + b) << endl;
                    }
                    return 0;
                }
                """,
                "Utilize an auxiliary hash map or prefix-sum structure to verify constraints before outputting results in O(n) time.",
                "O(n)",
                "O(n)",
                Arrays.asList(
                        "Check loop termination conditions (e.g. i < n vs i <= n).",
                        "Verify whether negative numbers or zeros are handled properly.",
                        "Trace your code with the smallest possible test case by hand."
                )
        );
    }

    private AnalysisParsedResult generateFallbackAnalysis(boolean isAccepted) {
        return new AnalysisParsedResult(
                isAccepted ? "Accepted Solution Analysis" : "Potential Algorithmic Bug",
                "The AI service could not complete dynamic synthesis at this moment. Review your logic against constraints and verify boundary values.",
                "Please check the failing test case input and compare your manual trace with the expected output.",
                "// Review your algorithm logic and ensure all edge cases are handled.",
                "Review time and space constraints specified in the problem statement.",
                "O(n)",
                "O(1)",
                Arrays.asList(
                        "Review array index boundaries.",
                        "Check for potential integer overflow or negative numbers."
                )
        );
    }
}
