import com.autoheal.config.AIConfig;
import com.autoheal.config.ResilienceConfig;
import com.autoheal.impl.ai.ResilientAIService;
import com.autoheal.model.AIAnalysisResult;
import org.testng.annotations.Test;

import java.util.concurrent.CompletableFuture;

/**
 * Simple test to verify OpenAI API connectivity and configuration
 * Run this before running the full test suite to diagnose OpenAI issues
 */
public class OpenAIConnectionTest {

    @Test(description = "Test OpenAI API connectivity and response")
    public void testOpenAIConnection() {
        System.out.println("============================================================");
        System.out.println("OpenAI API Connection Test");
        System.out.println("============================================================\n");

        try {
            // Load configuration from autoheal.properties
            System.out.println("[1/5] Loading configuration from autoheal.properties...");
            AIConfig config = AIConfig.fromProperties("autoheal.properties");

            System.out.println("✓ Configuration loaded successfully");
            System.out.println("    Provider: " + config.getProvider());
            System.out.println("    Model: " + config.getModel());
            System.out.println("    API URL: " + config.getApiUrl());
            System.out.println("    Timeout: " + config.getTimeout().getSeconds() + "s");
            System.out.println("    Max Retries: " + config.getMaxRetries());
            System.out.println("    Visual Analysis: " + (config.isVisualAnalysisEnabled() ? "enabled" : "disabled"));
            System.out.println("    API Key: " + (config.getApiKey() != null ? config.getApiKey().substring(0, 10) + "..." : "NOT SET"));
            System.out.println();

            // Create AI service with resilience config
            System.out.println("[2/5] Creating ResilientAIService...");
            ResilienceConfig resilienceConfig = ResilienceConfig.builder().build();
            ResilientAIService aiService = new ResilientAIService(config, resilienceConfig);
            System.out.println("✓ AI Service created successfully\n");

            // Test DOM analysis (text-based)
            System.out.println("[3/5] Testing DOM Analysis (text-based)...");
            String testPageSource = """
                <html>
                <body>
                    <button id="submit-btn" class="primary-button">Submit</button>
                    <button id="cancel-btn" class="secondary-button">Cancel</button>
                    <input type="text" placeholder="Enter your name" />
                </body>
                </html>
                """;

            String testDescription = "Submit button";
            String originalLocator = "page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Submit'))";

            System.out.println("    Page Source: " + testPageSource.length() + " characters");
            System.out.println("    Description: " + testDescription);
            System.out.println("    Original Locator: " + originalLocator);
            System.out.println();

            long startTime = System.currentTimeMillis();

            CompletableFuture<AIAnalysisResult> domFuture = aiService.analyzeDOM(
                testPageSource,
                testDescription,
                originalLocator,
                com.autoheal.model.AutomationFramework.PLAYWRIGHT
            );

            System.out.println("    Waiting for OpenAI response...");
            AIAnalysisResult domResult = domFuture.get(); // Blocking call

            long elapsedTime = System.currentTimeMillis() - startTime;

            System.out.println("✓ DOM Analysis completed in " + elapsedTime + "ms");
            boolean hasResult = (domResult.getRecommendedSelector() != null && !domResult.getRecommendedSelector().isEmpty())
                    || (domResult.getPlaywrightLocator() != null);
            System.out.println("    Success: " + hasResult);
            System.out.println("    Recommended Selector: " + domResult.getRecommendedSelector());
            System.out.println("    Reasoning: " + domResult.getReasoning());
            System.out.println("    Confidence: " + domResult.getConfidence());
            System.out.println();

            if (!hasResult) {
                System.err.println("✗ DOM Analysis FAILED!");
                System.err.println("    Error: " + domResult.getReasoning());
                throw new AssertionError("OpenAI DOM analysis failed: " + domResult.getReasoning());
            }

            // Test summary
            System.out.println("[4/5] Testing Performance...");
            if (elapsedTime < 5000) {
                System.out.println("✓ Response time: EXCELLENT (" + elapsedTime + "ms < 5s)");
            } else if (elapsedTime < 15000) {
                System.out.println("✓ Response time: GOOD (" + elapsedTime + "ms < 15s)");
            } else if (elapsedTime < 30000) {
                System.out.println("⚠ Response time: SLOW (" + elapsedTime + "ms < 30s) - Consider increasing timeout");
            } else {
                System.out.println("✗ Response time: TOO SLOW (" + elapsedTime + "ms > 30s) - INCREASE TIMEOUT!");
            }
            System.out.println();

            System.out.println("[5/5] Test Summary");
            System.out.println("============================================================");
            System.out.println("✓ OpenAI API is working correctly!");
            System.out.println("✓ Configuration is valid");
            System.out.println("✓ DOM analysis is functional");
            System.out.println("✓ Response time: " + elapsedTime + "ms");
            System.out.println("============================================================");
            System.out.println();
            System.out.println("You can now run your full test suite:");
            System.out.println("  mvn test -Dtest=SignUpPageAutohealTest");
            System.out.println();

        } catch (Exception e) {
            System.err.println("\n============================================================");
            System.err.println("✗ TEST FAILED!");
            System.err.println("============================================================");
            System.err.println();
            System.err.println("Error: " + e.getClass().getSimpleName());
            System.err.println("Message: " + e.getMessage());
            System.err.println();

            // Provide specific guidance based on error type
            if (e.getMessage() != null) {
                String msg = e.getMessage().toLowerCase();

                if (msg.contains("401") || msg.contains("unauthorized")) {
                    System.err.println("DIAGNOSIS: Invalid API Key");
                    System.err.println("  - Check your API key in autoheal.properties");
                    System.err.println("  - Verify it starts with 'sk-proj-' or 'sk-'");
                    System.err.println("  - Get a new key at: https://platform.openai.com/api-keys");

                } else if (msg.contains("429") || msg.contains("rate limit")) {
                    System.err.println("DIAGNOSIS: Rate Limit or No Credits");
                    System.err.println("  - Check your usage at: https://platform.openai.com/account/usage");
                    System.err.println("  - Add credits at: https://platform.openai.com/account/billing");
                    System.err.println("  - Check rate limits at: https://platform.openai.com/account/rate-limits");

                } else if (msg.contains("timeout") || msg.contains("timed out")) {
                    System.err.println("DIAGNOSIS: Timeout - OpenAI too slow");
                    System.err.println("  - Increase timeout in autoheal.properties:");
                    System.err.println("    autoheal.ai.timeout=60s");

                } else if (msg.contains("500") || msg.contains("502") || msg.contains("503")) {
                    System.err.println("DIAGNOSIS: OpenAI Server Error");
                    System.err.println("  - Check OpenAI status: https://status.openai.com/");
                    System.err.println("  - Try again in a few minutes");

                } else if (msg.contains("api key") || msg.contains("required")) {
                    System.err.println("DIAGNOSIS: Missing API Key");
                    System.err.println("  - Set OPENAI_API_KEY environment variable, or");
                    System.err.println("  - Add autoheal.ai.api-key=your-key in autoheal.properties");

                } else {
                    System.err.println("DIAGNOSIS: Unknown Error");
                    System.err.println("  - Enable debug logging in autoheal.properties:");
                    System.err.println("    autoheal.logging.level=DEBUG");
                    System.err.println("    autoheal.reporting.console-logging=true");
                    System.err.println("  - Check the full stack trace above");
                }
            }

            System.err.println();
            e.printStackTrace();
            throw new AssertionError("OpenAI connection test failed", e);
        }
    }
}
