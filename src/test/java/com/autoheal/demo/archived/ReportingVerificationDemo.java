package com.autoheal.demo;

import com.autoheal.AutoHealLocator;
import com.autoheal.config.AIConfig;
import com.autoheal.config.AutoHealConfiguration;
import com.autoheal.impl.adapter.PlaywrightWebAutomationAdapter;
import com.autoheal.model.AIProvider;
import com.microsoft.playwright.*;
import org.testng.annotations.*;

import static com.autoheal.config.ReportingConfig.enabledWithDefaults;

/**
 * Reporting Verification Demo - Tests that Playwright reporting is working
 *
 * This test verifies that the Playwright find() method properly logs to reports.
 * Uses working locators to avoid needing AI healing.
 *
 * Quick Run:
 * mvn test -Dtest=ReportingVerificationDemo
 *
 * @author AutoHeal Framework
 */
public class ReportingVerificationDemo {

    private Playwright playwright;
    private Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    @BeforeClass
    public void setup() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🧪 REPORTING VERIFICATION DEMO");
        System.out.println("=".repeat(80));
        System.out.println("This test verifies Playwright reporting is working.");
        System.out.println("Using WORKING locators - no AI healing required.");
        System.out.println("=".repeat(80) + "\n");

        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false)
                .setSlowMo(300));
        page = browser.newPage();
        page.setDefaultTimeout(30000);

        // Create AutoHeal with reporting enabled, using MOCK provider (no API key needed)
        AutoHealConfiguration config = AutoHealConfiguration.builder()
                .ai(AIConfig.builder()
                        .provider(AIProvider.MOCK)  // Use MOCK provider - no API key needed
                        .build())
                .reporting(enabledWithDefaults())
                .build();

        autoHeal = AutoHealLocator.builder()
                .withWebAdapter(new PlaywrightWebAutomationAdapter(page))
                .withConfiguration(config)
                .build();

        System.out.println("✅ AutoHealLocator created with reporting enabled");
        System.out.println("✅ Using MOCK AI provider (no API key required)\n");
    }

    @AfterClass
    public void teardown() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🔄 Shutting down AutoHeal and generating reports...");

        // CRITICAL: Shutdown AutoHeal to generate reports
        if (autoHeal != null) {
            autoHeal.shutdown();
            System.out.println("✅ Reports generated!");
            System.out.println("📊 Check: AutoHeal_Report_*.html in current directory");
        }

        if (page != null) page.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();

        System.out.println("=".repeat(80) + "\n");
    }

    @Test(description = "Verify Playwright operations are logged to reports")
    public void testPlaywrightReportingWorks() {
        System.out.println("\n🌐 Navigating to OrangeHRM...");
        page.navigate("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        page.waitForLoadState();
        System.out.println("✅ Page loaded\n");

        // ============================================================
        // TEST 1: USERNAME FIELD (Working locator - should log as ORIGINAL_SELECTOR)
        // ============================================================
        System.out.println("━".repeat(80));
        System.out.println("TEST 1: Finding username field with CORRECT locator");
        System.out.println("━".repeat(80));
        System.out.println("✅ Using correct placeholder: 'Username'");
        System.out.println("📊 This should be logged as 'ORIGINAL_SELECTOR' in report\n");

        Locator usernameField = autoHeal.find(
                page,
                page.getByPlaceholder("Username"),  // ← CORRECT
                "Username input field on login page"
        );

        System.out.println("✅ Found username field (should appear in report)\n");
        usernameField.fill("Admin");
        System.out.println("📝 Filled username\n");

        // ============================================================
        // TEST 2: PASSWORD FIELD (Working locator - should log as ORIGINAL_SELECTOR)
        // ============================================================
        System.out.println("━".repeat(80));
        System.out.println("TEST 2: Finding password field with CORRECT locator");
        System.out.println("━".repeat(80));
        System.out.println("✅ Using correct placeholder: 'Password'");
        System.out.println("📊 This should be logged as 'ORIGINAL_SELECTOR' in report\n");

        Locator passwordField = autoHeal.find(
                page,
                page.getByPlaceholder("Password"),  // ← CORRECT
                "Password input field on login page"
        );

        System.out.println("✅ Found password field (should appear in report)\n");
        passwordField.fill("admin123");
        System.out.println("📝 Filled password\n");

        // ============================================================
        // TEST 3: LOGIN BUTTON (Working locator - should log as ORIGINAL_SELECTOR)
        // ============================================================
        System.out.println("━".repeat(80));
        System.out.println("TEST 3: Finding login button with CORRECT locator");
        System.out.println("━".repeat(80));
        System.out.println("✅ Using correct CSS selector: 'button[type=\"submit\"]'");
        System.out.println("📊 This should be logged as 'ORIGINAL_SELECTOR' in report\n");

        Locator loginButton = autoHeal.find(
                page,
                page.locator("button[type=\"submit\"]"),  // ← CORRECT CSS selector
                "Login button on login page"
        );

        System.out.println("✅ Found login button (should appear in report)\n");
        loginButton.click();
        System.out.println("🖱️  Clicked login button\n");

        page.waitForLoadState();

        System.out.println("━".repeat(80));
        System.out.println("✅ TEST COMPLETED!");
        System.out.println("━".repeat(80));
        System.out.println("📊 Expected Report Contents:");
        System.out.println("   - Total Selectors: 3 (NOT 0!)");
        System.out.println("   - Original Selectors: 3 (all worked on first try)");
        System.out.println("   - Table should show 3 rows with strategy 'ORIGINAL_SELECTOR'");
        System.out.println("━".repeat(80) + "\n");
    }
}
