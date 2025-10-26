package com.autoheal.demo.tests;

import com.autoheal.AutoHealLocator;
import com.autoheal.config.AIConfig;
import com.autoheal.config.AutoHealConfiguration;
import com.autoheal.impl.adapter.PlaywrightWebAutomationAdapter;
import com.autoheal.model.AIProvider;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;

import static com.autoheal.config.ReportingConfig.enabledWithDefaults;
import static com.autoheal.demo.utils.AutoHealManager.createMinimalAutoHeal;

/**
 * Simple Healing Demo - Guaranteed to trigger AI healing and generate detailed reports
 *
 * This test intentionally uses a WRONG locator to force AI healing.
 * Perfect for seeing AutoHeal in action and generating reports with healing details.
 *
 *
 * @author Sanjay
 */
public class SimpleHealingDemo {

    private Playwright playwright;
    private Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    @BeforeClass
    public void setup() throws IOException {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🧪 SIMPLE HEALING DEMO - Intentional Locator Failure");
        System.out.println("=".repeat(80));
        System.out.println("This test uses a WRONG locator to force AI healing.");
        System.out.println("Watch for AI healing in action!");
        System.out.println("=".repeat(80) + "\n");

        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false)  // Watch it happen!
                .setSlowMo(500));    // Slow down to see
        page = browser.newPage();
        page.setDefaultTimeout(30000);

        clearCacheDirectory();
        // Create AutoHeal with reporting enabled AND persistent file-based caching
        // Load AI configuration from autoheal.properties file

        autoHeal = createMinimalAutoHeal(page);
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

    @Test(description = "Test AI healing with intentionally wrong locator")
    public void testIntentionalHealing() {
        System.out.println("\n🌐 Navigating to OrangeHRM...");
        page.navigate("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        page.waitForLoadState();
        System.out.println("✅ Page loaded\n");

        // ============================================================
        // TEST 1: WRONG USERNAME LOCATOR (Will trigger AI healing)'
        // ============================================================
        System.out.println("━".repeat(80));
        System.out.println("TEST 1: Intentionally WRONG username locator");
        System.out.println("━".repeat(80));
        System.out.println("❌ Using wrong placeholder: 'Username_WRONG'");
        System.out.println("⏳ AutoHeal will detect failure and call AI...\n");

        Locator usernameField = autoHeal.find(
                page,
                page.getByPlaceholder("Username_WRONG"),  // ← INTENTIONALLY WRONG!
                "Username input field on login page"
        );

        System.out.println("✅ AI healed the locator!");
        System.out.println("✅ Found username field using healed selector\n");

        usernameField.fill("Admin");
        System.out.println("📝 Filled username\n");

        // ============================================================
        // TEST 2: CORRECT PASSWORD LOCATOR (No healing needed)
        // ============================================================
        System.out.println("━".repeat(80));
        System.out.println("TEST 2: Correct password locator");
        System.out.println("━".repeat(80));
        System.out.println("✅ Using correct placeholder: 'Password'");
        System.out.println("⚡ No AI healing needed (works on first try)\n");

        Locator passwordField = autoHeal.find(
                page,
                page.getByPlaceholder("Password"),  // ← CORRECT
                "Password input field on login page"
        );

        System.out.println("✅ Found password field (no healing needed)\n");

        passwordField.fill("admin123");
        System.out.println("📝 Filled password\n");

        // ============================================================
        // TEST 3: WRONG BUTTON LOCATOR (Will trigger AI healing)
        // ============================================================
        System.out.println("━".repeat(80));
        System.out.println("TEST 3: Intentionally WRONG button locator");
        System.out.println("━".repeat(80));
        System.out.println("❌ Using wrong button name: 'Submit_WRONG'");
        System.out.println("⏳ AutoHeal will detect failure and call AI...\n");

        Locator loginButton = autoHeal.find(
                page,
                page.getByRole(AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Submit_WRONG")),  // ← INTENTIONALLY WRONG!
                "Login button on login page"
        );

        System.out.println("✅ AI healed the button locator!");
        System.out.println("✅ Found login button using healed selector\n");

        loginButton.click();
        System.out.println("🖱️  Clicked login button\n");

        page.waitForLoadState();

        // Verify login
        Assert.assertTrue(page.url().contains("dashboard"),
            "Should be on dashboard after login");

        System.out.println("━".repeat(80));
        System.out.println("✅ LOGIN SUCCESSFUL!");
        System.out.println("━".repeat(80));
        System.out.println("📊 Summary:");
        System.out.println("   - Username: Healed by AI ✅");
        System.out.println("   - Password: Worked on first try ✅");
        System.out.println("   - Login Button: Healed by AI ✅");
        System.out.println("━".repeat(80) + "\n");
    }

    public static void clearCacheDirectory() throws IOException {
        File cacheDir = new File(System.getProperty("user.home") + "/.autoheal/cache");
        if (cacheDir.exists() && cacheDir.isDirectory()) {
            // Delete only the cache files, not the directory itself
            File[] files = cacheDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && !file.delete()) {
                        System.err.println("Failed to delete: " + file);
                    }
                }
            }
        }
    }


}
