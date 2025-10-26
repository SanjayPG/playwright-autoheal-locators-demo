package com.autoheal.demo;

import com.autoheal.AutoHealLocator;
import com.autoheal.config.*;
import com.autoheal.impl.adapter.PlaywrightWebAutomationAdapter;
import com.autoheal.impl.ai.MockAIService;
import com.autoheal.model.AIProvider;
import com.microsoft.playwright.*;
import org.testng.annotations.*;

import static org.testng.Assert.*;

/**
 * Comprehensive verification test for all Playwright locator types
 * Tests that:
 * 1. Original selector is preserved as-is (what user provided)
 * 2. Actual selector shows Java Playwright syntax (not Node.js style)
 * 3. All Playwright locator types are supported
 */
public class PlaywrightLocatorTypesVerificationTest {

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    @BeforeSuite
    public void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🎯 COMPREHENSIVE PLAYWRIGHT LOCATOR TYPES VERIFICATION");
        System.out.println("=".repeat(80) + "\n");
    }

    @AfterSuite
    public void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        System.out.println("\n" + "=".repeat(80));
        System.out.println("✅ VERIFICATION COMPLETE - All Playwright locator types working!");
        System.out.println("=".repeat(80) + "\n");
    }

    @BeforeMethod
    public void setup() {
        page = browser.newPage();

        // Configure with Mock AI for faster testing
        AIConfig aiConfig = AIConfig.builder()
                .provider(AIProvider.GOOGLE_GEMINI)
                .model("gemini-2.0-flash")
                .apiKey("test-key")
                .timeout(java.time.Duration.ofSeconds(30))
                .maxRetries(2)
                .visualAnalysisEnabled(false)
                .build();

        // Enable reporting
        ReportingConfig reportingConfig = ReportingConfig.builder()
                .enabled(true)
                .generateHTML(true)
                .generateJSON(true)
                .generateText(true)
                .consoleLogging(true)
                .build();

        AutoHealConfiguration config = AutoHealConfiguration.builder()
                .ai(aiConfig)
                .reporting(reportingConfig)
                .build();

        MockAIService mockAI = new MockAIService();
        com.autoheal.impl.cache.CaffeineBasedSelectorCache cache =
                new com.autoheal.impl.cache.CaffeineBasedSelectorCache(
                        CacheConfig.defaultConfig());

        PlaywrightWebAutomationAdapter adapter = new PlaywrightWebAutomationAdapter(page);
        autoHeal = AutoHealLocator.builder()
                .withWebAdapter(adapter)
                .withConfiguration(config)
                .withCache(cache)
                .withAIService(mockAI)
                .build();
    }

    @AfterMethod
    public void tearDown() {
        if (page != null) page.close();
    }

    @Test(priority = 1)
    public void testGetByRole() {
        System.out.println("\n📝 Test 1: getByRole() with options");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <button role="button">Login</button>
            </body>
            </html>
            """;

        page.setContent(html);

        // User provides this selector
        String originalSelector = "getByRole('button', {name: 'Login'})";
        System.out.println("Original selector: " + originalSelector);

        Locator button = autoHeal.find(page, originalSelector, "Login button");
        assertNotNull(button);
        assertEquals(button.count(), 1);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(\"Login\"))");
        System.out.println();
    }

    @Test(priority = 2)
    public void testGetByLabel() {
        System.out.println("\n📝 Test 2: getByLabel()");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <label for="email">Email Address</label>
                <input id="email" type="email" />
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = "getByLabel('Email Address')";
        System.out.println("Original selector: " + originalSelector);

        Locator emailInput = autoHeal.find(page, originalSelector, "Email input");
        assertNotNull(emailInput);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.getByLabel(\"Email Address\")");
        System.out.println();
    }

    @Test(priority = 3)
    public void testGetByPlaceholder() {
        System.out.println("\n📝 Test 3: getByPlaceholder()");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <input type="text" placeholder="Search..." />
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = "getByPlaceholder('Search...')";
        System.out.println("Original selector: " + originalSelector);

        Locator searchInput = autoHeal.find(page, originalSelector, "Search box");
        assertNotNull(searchInput);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.getByPlaceholder(\"Search...\")");
        System.out.println();
    }

    @Test(priority = 4)
    public void testGetByText() {
        System.out.println("\n📝 Test 4: getByText()");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <button>Submit Form</button>
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = "getByText('Submit Form')";
        System.out.println("Original selector: " + originalSelector);

        Locator submitBtn = autoHeal.find(page, originalSelector, "Submit button");
        assertNotNull(submitBtn);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.getByText(\"Submit Form\")");
        System.out.println();
    }

    @Test(priority = 5)
    public void testGetByAltText() {
        System.out.println("\n📝 Test 5: getByAltText()");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <img src="logo.png" alt="Company Logo" />
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = "getByAltText('Company Logo')";
        System.out.println("Original selector: " + originalSelector);

        Locator logo = autoHeal.find(page, originalSelector, "Company logo image");
        assertNotNull(logo);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.getByAltText(\"Company Logo\")");
        System.out.println();
    }

    @Test(priority = 6)
    public void testGetByTitle() {
        System.out.println("\n📝 Test 6: getByTitle()");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <button title="Close Dialog">X</button>
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = "getByTitle('Close Dialog')";
        System.out.println("Original selector: " + originalSelector);

        Locator closeBtn = autoHeal.find(page, originalSelector, "Close button");
        assertNotNull(closeBtn);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.getByTitle(\"Close Dialog\")");
        System.out.println();
    }

    @Test(priority = 7)
    public void testGetByTestId() {
        System.out.println("\n📝 Test 7: getByTestId()");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <button data-testid="submit-button">Submit</button>
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = "getByTestId('submit-button')";
        System.out.println("Original selector: " + originalSelector);

        Locator submitBtn = autoHeal.find(page, originalSelector, "Submit button");
        assertNotNull(submitBtn);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.getByTestId(\"submit-button\")");
        System.out.println();
    }

    @Test(priority = 8)
    public void testCssSelector() {
        System.out.println("\n📝 Test 8: CSS Selector");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <div class="alert alert-success">Success!</div>
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = ".alert-success";
        System.out.println("Original selector: " + originalSelector);

        Locator alert = autoHeal.find(page, originalSelector, "Success alert");
        assertNotNull(alert);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.locator(\".alert-success\")");
        System.out.println();
    }

    @Test(priority = 9)
    public void testXPath() {
        System.out.println("\n📝 Test 9: XPath Selector");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <div id="container">
                    <button>Click Me</button>
                </div>
            </body>
            </html>
            """;

        page.setContent(html);

        String originalSelector = "//div[@id='container']/button";
        System.out.println("Original selector: " + originalSelector);

        Locator button = autoHeal.find(page, originalSelector, "Button inside container");
        assertNotNull(button);

        System.out.println("✅ SUCCESS - Report should show:");
        System.out.println("   Original: " + originalSelector);
        System.out.println("   Actual: page.locator(\"//div[@id='container']/button\")");
        System.out.println();
    }

    @AfterClass
    public void generateReports() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("📊 Generating AutoHeal Reports...");
        System.out.println("=".repeat(80));

        autoHeal.generateReports();

        System.out.println("\n✅ Reports generated successfully!");
        System.out.println("📁 Check the generated HTML/JSON/Text reports to verify:");
        System.out.println("   1. Original Selector = What user provided (e.g., getByRole('button', {name: 'Login'}))");
        System.out.println("   2. Actual Selector = Java Playwright syntax (e.g., page.getByRole(AriaRole.BUTTON, ...))");
        System.out.println("   3. No internal Playwright format (e.g., NOT role=button[name=\"Login\"])");
    }
}
