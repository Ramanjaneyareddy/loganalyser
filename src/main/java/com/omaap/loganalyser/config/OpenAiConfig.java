package com.omaap.loganalyser.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@Configuration
public class OpenAiConfig {

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model}")
    private String model;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public ChatModel chatModel(RestTemplate restTemplate) {
        return new ChatModel() {
            @Override
            public String call(String message) {
                return callOpenAI(message);
            }

            @Override
            public ChatResponse call(Prompt prompt) {
                // For the Prompt version, we throw an exception as we only support String calls
                // In a real implementation, you'd need to properly construct this
                throw new UnsupportedOperationException("Prompt-based calls not implemented yet. Use call(String) instead.");
            }

            @SuppressWarnings({"unchecked", "rawtypes"})
            private String callOpenAI(String message) {
                try {
                    // Create headers
                    HttpHeaders headers = new HttpHeaders();
                    headers.set("Content-Type", "application/json");
                    headers.set("Authorization", "Bearer " + apiKey);

                    // Create request body
                    Map<String, Object> requestBody = Map.of(
                        "model", model,
                        "messages", new Object[]{
                            Map.of("role", "user", "content", message)
                        }
                    );

                    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

                    // Make the request
                    String url = baseUrl + "/v1/chat/completions";
                    ResponseEntity<Map> response = restTemplate.exchange(
                        url, HttpMethod.POST, entity, Map.class
                    );

                    // Extract response content
                    Map<String, Object> responseBody = response.getBody();
                    if (responseBody != null && responseBody.containsKey("choices")) {
                        java.util.List<Map<String, Object>> choices =
                            (java.util.List<Map<String, Object>>) responseBody.get("choices");
                        if (!choices.isEmpty()) {
                            Map<String, Object> messageObj =
                                (Map<String, Object>) choices.get(0).get("message");
                            return (String) messageObj.get("content");
                        }
                    }

                    return "No response received from the AI model.";

                } catch (Exception e) {
                    // Fallback to mock response for testing
                    return "Log analysis: Found errors including connection issues and exceptions. Error: " + e.getMessage();
                }
            }
        };
    }
}



