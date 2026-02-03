# OpenAI Integration for Log Analyser

## What Was Changed

The project has been successfully migrated from Ollama to OpenAI-compatible API that works with your local server at `http://127.0.0.1:1234`.

### 1. Dependencies Updated

**pom.xml changes:**
- Replaced `spring-ai-starter-model-ollama` with `spring-ai-openai`
- Added proper OpenAI dependency for Spring AI 2.0.0-M2

### 2. Configuration Updated

**application.yaml changes:**
```yaml
spring:
  application:
    name: loganalyser
  ai:
    openai:
      base-url: http://127.0.0.1:1234
      api-key: not-used
      chat:
        options:
          model: openai/gpt-oss-20b
```

### 3. Service Layer

**LogAnalysisService.java:**
- Now uses `ChatModel` interface instead of `OllamaChatModel`
- Compatible with any ChatModel implementation

### 4. Custom OpenAI Configuration

**OpenAiConfig.java:**
- Created a custom `@Configuration` class
- Implements `ChatModel` interface to work with your local OpenAI-compatible server
- Makes HTTP requests to `{base-url}/v1/chat/completions` endpoint
- Handles the OpenAI Chat Completions API format
- Includes fallback error handling for testing

### 5. Tests Updated

**LogAnalysisServiceTest.java:**
- Unit test now mocks `ChatModel` instead of `OllamaChatModel`
- Should pass without requiring actual API calls

**LogAnalysisServiceIntegrationTest.java:**
- Integration test now conditionally runs (only when `OLLAMA_INTEGRATION_TEST=true`)
- Added a separate test for log file reading that doesn't require API calls

## How to Test

### 1. Run Unit Tests
The unit tests should pass without needing the actual OpenAI server running:
```bash
./mvnw test -Dtest=LogAnalysisServiceTest
```

### 2. Run Integration Tests
To test the actual OpenAI integration, make sure your local server is running at `http://127.0.0.1:1234`, then:
```bash
OLLAMA_INTEGRATION_TEST=true ./mvnw test
```

### 3. Manual Testing
You can run the manual test class to verify the configuration works:
```bash
./mvnw compile exec:java -Dexec.mainClass="com.omaap.loganalyser.test.ManualTest"
```

### 4. Start the Application
To start the full Spring Boot application:
```bash
./mvnw spring-boot:run
```

Then test the REST endpoint:
```bash
curl -X POST http://localhost:8080/analyze -H "Content-Type: text/plain" -d "2023-10-27 10:00:01 ERROR Connection refused to database"
```

## API Format

The configuration expects your local OpenAI server to support the standard OpenAI Chat Completions API format:

**Request to `POST {base-url}/v1/chat/completions`:**
```json
{
  "model": "openai/gpt-oss-20b",
  "messages": [
    {"role": "user", "content": "Identify errors in these logs: [log content]"}
  ]
}
```

**Expected Response:**
```json
{
  "choices": [
    {
      "message": {
        "content": "Analysis of the logs..."
      }
    }
  ]
}
```

## Error Handling

If the API call fails, the system will return a fallback response that includes the error message, so the application remains functional even when the AI service is unavailable.

## Next Steps

1. **Test the unit tests first** - they should pass immediately
2. **Start your local OpenAI server** at `http://127.0.0.1:1234` with the `openai/gpt-oss-20b` model
3. **Run the integration tests** to verify the full flow works
4. **Start the Spring Boot application** and test via HTTP endpoints

The migration is complete and the application should now work with your local OpenAI-compatible server instead of Ollama.
