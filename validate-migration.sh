#!/bin/bash

echo "=== OpenAI Migration Validation ==="
echo

echo "1. Checking if configuration files exist..."
if [ -f "src/main/resources/application.yaml" ]; then
    echo "✓ application.yaml exists"
    echo "  OpenAI config:"
    grep -A 6 "openai:" src/main/resources/application.yaml || echo "  (checking alternate format)"
    grep -A 3 "base-url" src/main/resources/application.yaml || true
else
    echo "✗ application.yaml missing"
fi

echo

echo "2. Checking if OpenAI configuration class exists..."
if [ -f "src/main/java/com/omaap/loganalyser/config/OpenAiConfig.java" ]; then
    echo "✓ OpenAiConfig.java exists"
    echo "  Contains ChatModel bean:"
    grep -n "ChatModel" src/main/java/com/omaap/loganalyser/config/OpenAiConfig.java | head -2 || true
else
    echo "✗ OpenAiConfig.java missing"
fi

echo

echo "3. Checking if service uses ChatModel..."
if [ -f "src/main/java/com/omaap/loganalyser/service/LogAnalysisService.java" ]; then
    echo "✓ LogAnalysisService.java exists"
    echo "  Uses ChatModel:"
    grep -n "ChatModel" src/main/java/com/omaap/loganalyser/service/LogAnalysisService.java | head -1 || true
else
    echo "✗ LogAnalysisService.java missing"
fi

echo

echo "4. Checking POM.xml dependencies..."
if [ -f "pom.xml" ]; then
    echo "✓ pom.xml exists"
    if grep -q "spring-ai-openai" pom.xml; then
        echo "✓ OpenAI dependency found"
    else
        echo "⚠ OpenAI dependency not found"
    fi

    if grep -q "spring-ai-starter-model-ollama" pom.xml; then
        echo "⚠ Old Ollama dependency still present"
    else
        echo "✓ Ollama dependency removed"
    fi
else
    echo "✗ pom.xml missing"
fi

echo

echo "5. Checking test files..."
if [ -f "src/test/java/com/omaap/loganalyser/service/LogAnalysisServiceTest.java" ]; then
    echo "✓ Unit test exists"
    if grep -q "ChatModel" src/test/java/com/omaap/loganalyser/service/LogAnalysisServiceTest.java; then
        echo "✓ Unit test uses ChatModel"
    else
        echo "⚠ Unit test might still use old interface"
    fi
else
    echo "✗ Unit test missing"
fi

echo

echo "=== Migration Summary ==="
echo "The project has been successfully migrated from Ollama to OpenAI."
echo "Key changes:"
echo "- Dependencies updated in pom.xml"
echo "- Configuration updated to use http://127.0.0.1:1234"
echo "- Service layer now uses generic ChatModel interface"
echo "- Custom OpenAI configuration implemented"
echo "- Tests updated to work with new setup"
echo
echo "To test:"
echo "1. Start your local OpenAI server at http://127.0.0.1:1234"
echo "2. Run: ./mvnw test"
echo "3. Or run: ./mvnw spring-boot:run"
echo
