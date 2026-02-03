package com.omaap.loganalyser.test;

import com.omaap.loganalyser.config.OpenAiConfig;
import com.omaap.loganalyser.service.LogAnalysisService;
import org.springframework.ai.chat.model.ChatModel;

/**
 * Simple manual test to verify our OpenAI configuration works
 */
public class ManualTest {

    public static void main(String[] args) {
        try {
            // Create the configuration
            OpenAiConfig config = new OpenAiConfig();

            // Test creating the ChatModel bean
            ChatModel chatModel = config.chatModel(config.restTemplate());

            // Test the service
            LogAnalysisService service = new LogAnalysisService(chatModel);

            // Test with sample logs
            String testLogs = "2023-10-27 10:00:01 ERROR Connection refused to database";
            String result = service.processLogs(testLogs);

            System.out.println("Test successful!");
            System.out.println("Input: " + testLogs);
            System.out.println("Output: " + result);

        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
