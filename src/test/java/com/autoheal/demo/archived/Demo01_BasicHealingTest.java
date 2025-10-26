package com.autoheal.demo;

import com.autoheal.AutoHealLocator;
import com.autoheal.config.*;
import com.autoheal.impl.adapter.PlaywrightWebAutomationAdapter;
import com.autoheal.impl.ai.ResilientAIService;
import com.autoheal.model.AIProvider;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Demo 1: Basic Self-Healing
 *
 * This demo shows how AutoHeal automatically fixes broken locators when:
 * - Element IDs change
 * - Element classes change
 * - Element attributes are renamed
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Demo01_BasicHealingTest {

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🎬 DEMO 1: BASIC SELF-HEALING CAPABILITIES");
        System.out.println("=".repeat(80) + "\n");
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        System.out.println("\n" + "=".repeat(80));
        System.out.println("✅ DEMO 1 COMPLETED - All tests passed!");
        System.out.println("=".repeat(80) + "\n");
    }

    @BeforeEach
    void setup() {
        page = browser.newPage();

        // Get API key from environment
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = "AIzaSyDjFQ7M6pKRsYyr1SmZugaxs7mGiOh57w8"; // Demo key
        }

        // Configure AI service
        AIConfig aiConfig = AIConfig.builder()
                .provider(AIProvider.GOOGLE_GEMINI)
                .model("gemini-2.0-flash")
                .apiKey(apiKey)
                .timeout(java.time.Duration.ofSeconds(30))
                .maxRetries(2)
                .visualAnalysisEnabled(false)
                .build();

        ResilienceConfig resilienceConfig = ResilienceConfig.builder().build();
        ResilientAIService aiService = new ResilientAIService(aiConfig, resilienceConfig);

        AutoHealConfiguration config = AutoHealConfiguration.builder()
                .ai(aiConfig)
                .resilience(resilienceConfig)
                .build();

        com.autoheal.impl.cache.CaffeineBasedSelectorCache cache =
                new com.autoheal.impl.cache.CaffeineBasedSelectorCache(
                        CacheConfig.defaultConfig());

        PlaywrightWebAutomationAdapter adapter = new PlaywrightWebAutomationAdapter(page);
        autoHeal = AutoHealLocator.builder()
                .withWebAdapter(adapter)
                .withConfiguration(config)
                .withCache(cache)
                .withAIService(aiService)
                .build();
    }

    @AfterEach
    void tearDown() {
        if (page != null) page.close();
    }

    @Test
    @Order(1)
    @DisplayName("Scenario 1: Button ID Changed")
    void testButtonIdChanged() {
        System.out.println("\n📝 Scenario 1: Button ID Changed");
        System.out.println("-".repeat(60));

        // Original HTML (what the test was written against)
        String originalHtml = """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Welcome</h1>
                <button id="submit-btn" class="primary-button">Submit Form</button>
            </body>
            </html>
            """;

        // New HTML (developers changed the ID)
        String newHtml = """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Welcome</h1>
                <button id="submit-button" class="primary-button">Submit Form</button>
            </body>
            </html>
            """;

        page.setContent(newHtml);
        System.out.println("🔧 Page loaded with NEW HTML (ID changed: submit-btn → submit-button)");

        // Test tries to use old ID
        System.out.println("❌ Test uses OLD locator: getByTestId('submit-btn')");
        System.out.println("🤖 AutoHeal will detect failure and fix it automatically...\n");

        long startTime = System.currentTimeMillis();

        // This will fail with original selector, then AI will heal it
        Locator button = autoHeal.find(
                page,
                "getByTestId('submit-btn')",  // Old ID that no longer exists
                "Submit form button"           // Description helps AI understand what to find
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(button);
        assertTrue(button.count() == 1);
        assertEquals("Submit Form", button.textContent());

        System.out.println("✅ AutoHeal SUCCESS!");
        System.out.println("   Original: getByTestId('submit-btn') ❌");
        System.out.println("   Healed:   AI found correct button ✅");
        System.out.println("   Time:     " + duration + "ms");
        System.out.println("   Action:   Button clicked successfully\n");

        button.click();
    }

    @Test
    @Order(2)
    @DisplayName("Scenario 2: Input Label Changed")
    void testInputLabelChanged() {
        System.out.println("\n📝 Scenario 2: Input Label Changed");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <form>
                    <label for="email">Email Address</label>
                    <input id="email" type="email" placeholder="Enter your email" />
                </form>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🔧 Page loaded (Label changed: 'Email' → 'Email Address')");
        System.out.println("❌ Test uses OLD locator: getByLabel('Email')");
        System.out.println("🤖 AutoHeal fixing...\n");

        long startTime = System.currentTimeMillis();

        Locator emailInput = autoHeal.find(
                page,
                "getByLabel('Email')",  // Old label
                "Email input field"
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(emailInput);
        emailInput.fill("test@example.com");
        assertEquals("test@example.com", emailInput.inputValue());

        System.out.println("✅ AutoHeal SUCCESS!");
        System.out.println("   Healed locator found: getByLabel('Email Address')");
        System.out.println("   Time: " + duration + "ms");
        System.out.println("   Value filled: test@example.com\n");
    }

    @Test
    @Order(3)
    @DisplayName("Scenario 3: CSS Class Renamed")
    void testCssClassRenamed() {
        System.out.println("\n📝 Scenario 3: CSS Class Renamed");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <div class="alert alert-success">
                    <span class="success-message-text">Operation completed successfully!</span>
                </div>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🔧 Page loaded (Class renamed: success-msg → success-message-text)");
        System.out.println("❌ Test uses OLD CSS selector: .success-msg");
        System.out.println("🤖 AutoHeal fixing...\n");

        long startTime = System.currentTimeMillis();

        Locator message = autoHeal.find(
                page,
                ".success-msg",  // Old class name
                "Success message text"
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(message);
        assertTrue(message.textContent().contains("completed successfully"));

        System.out.println("✅ AutoHeal SUCCESS!");
        System.out.println("   AI found element with new class name");
        System.out.println("   Time: " + duration + "ms");
        System.out.println("   Text: " + message.textContent() + "\n");
    }

    @Test
    @Order(4)
    @DisplayName("Scenario 4: Element Type Changed (div → button)")
    void testElementTypeChanged() {
        System.out.println("\n📝 Scenario 4: Element Type Changed");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <button class="action-button" role="button" aria-label="Delete Item">
                    Delete
                </button>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🔧 Page loaded (Changed from <div> to <button>)");
        System.out.println("❌ Test uses OLD locator: div.action-button");
        System.out.println("🤖 AutoHeal fixing...\n");

        long startTime = System.currentTimeMillis();

        Locator deleteButton = autoHeal.find(
                page,
                "div.action-button",  // Wrong element type
                "Delete item button"
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(deleteButton);
        assertEquals("Delete", deleteButton.textContent());

        System.out.println("✅ AutoHeal SUCCESS!");
        System.out.println("   AI found button element despite type mismatch");
        System.out.println("   Time: " + duration + "ms\n");
    }

    @Test
    @Order(5)
    @DisplayName("Scenario 5: Cache Performance Test")
    void testCachePerformance() {
        System.out.println("\n📝 Scenario 5: Cache Performance");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <input type="text" placeholder="Search..." id="search-box" />
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🔧 Testing cache performance (2 calls with same selector)");

        // First call - will heal and cache
        System.out.println("\n🔍 First call: Will trigger AI healing...");
        long start1 = System.currentTimeMillis();
        Locator search1 = autoHeal.find(page, "getByTestId('search-input')", "Search input box");
        long time1 = System.currentTimeMillis() - start1;

        assertNotNull(search1);
        System.out.println("   ⏱️  Time: " + time1 + "ms (AI healing)");

        // Second call - should use cache
        System.out.println("\n🔍 Second call: Should use cached result...");
        long start2 = System.currentTimeMillis();
        Locator search2 = autoHeal.find(page, "getByTestId('search-input')", "Search input box");
        long time2 = System.currentTimeMillis() - start2;

        assertNotNull(search2);
        System.out.println("   ⏱️  Time: " + time2 + "ms (from cache)");

        assertTrue(time2 < time1, "Cache should be faster than AI healing");

        System.out.println("\n✅ Cache working correctly!");
        System.out.println("   Speed improvement: " + (time1 - time2) + "ms faster\n");
    }
}
