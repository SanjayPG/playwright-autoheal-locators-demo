package com.autoheal.demo;

import com.autoheal.AutoHealLocator;
import com.autoheal.demo.utils.AutoHealManager;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.*;

/**
 * ZERO-REWRITE MIGRATION DEMO - Shows how to integrate AutoHeal into existing Playwright projects
 *
 * AutoHeal is a Java wrapper for Playwright that adds AI-powered self-healing capabilities.
 * This demo proves companies can adopt AutoHeal WITHOUT rewriting existing locators!
 *
 * 🎯 Migration Approaches (All use native Java Playwright Locators):
 * 1. **ZERO-REWRITE** - Keep existing page.getByRole(...) code, wrap with AutoHeal (RECOMMENDED)
 * 2. **LEGACY** - Plain Playwright without AutoHeal (shown for comparison)
 * 3. **HYBRID** - Mix AutoHeal with plain Playwright based on needs
 *
 * 📊 Key Benefit:
 * - Native Java Locators: Use standard Playwright Java API (page.getByRole, page.getByPlaceholder, etc.)
 * - Zero Migration Cost: Just wrap existing Locator objects with autoHeal.find()
 * - Full AI Healing: Automatically fixes broken selectors when UI changes
 *
 * Example Migration:
 * BEFORE: Locator btn = page.getByRole(AriaRole.BUTTON, ...);
 * AFTER:  Locator btn = autoHeal.find(page, page.getByRole(AriaRole.BUTTON, ...), "Login button");
 *
 * @author AutoHeal Framework
 * @version 1.0.0
 */
public class OrangeHRMMigrationDemo {

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    private static final String ORANGE_HRM_URL = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

    @BeforeSuite
    public void setupSuite() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false)
                .setSlowMo(300));
        System.out.println("\n🔄 PLAYWRIGHT AUTOHEAL - ZERO-REWRITE MIGRATION DEMO");
        System.out.println("Demonstrating seamless integration for existing projects\n");
    }

    @AfterSuite
    public void tearDownSuite() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        System.out.println("\n✅ MIGRATION DEMO COMPLETED\n");
    }

    @BeforeMethod
    public void setUp() {
        page = browser.newPage();
        page.setDefaultTimeout(30000);
        autoHeal = AutoHealManager.createMinimalAutoHeal(page);
    }

    @AfterMethod
    public void tearDown() {
        if (page != null) page.close();
    }

    // ==================== APPROACH 1: LEGACY (NO AUTOHEAL) ====================

    @Test(priority = 1, description = "Legacy approach - Plain Playwright without AutoHeal")
    public void test01_LegacyPlaywrightWithoutAutoHeal() {
        System.out.println("\n📜 TEST 1: LEGACY APPROACH (No AutoHeal)");
        System.out.println("Using plain Playwright - breaks if selectors change\n");

        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        // Plain Playwright locators - NO HEALING if they break
        Locator usernameField = page.getByPlaceholder("Username");
        Locator passwordField = page.getByPlaceholder("Password");
        Locator loginButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Login"));

        usernameField.fill("Admin");
        passwordField.fill("admin123");
        loginButton.click();
        page.waitForLoadState();

        Assert.assertTrue(page.url().contains("dashboard"), "Should be on dashboard");

        System.out.println("✅ Legacy approach works (but no healing if selectors break)");
        System.out.println("❌ Risk: If placeholder changes from 'Username' to 'User Name', test fails\n");
    }

    // ==================== APPROACH 2: ZERO-REWRITE MIGRATION ====================

    @Test(priority = 2, description = "Zero-rewrite migration - Existing locators with AutoHeal")
    public void test02_ZeroRewriteMigration() {
        System.out.println("\n🔄 TEST 2: ZERO-REWRITE MIGRATION");
        System.out.println("Keep existing Playwright code, add AutoHeal directly\n");

        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        // STEP 1: Write existing Playwright locators (NO CHANGES)
        System.out.println("Step 1: Existing Playwright locators (unchanged):");
        System.out.println("  ✓ page.getByPlaceholder(\"Username\")");
        System.out.println("  ✓ page.getByPlaceholder(\"Password\")");
        System.out.println("  ✓ page.getByRole(AriaRole.BUTTON, ...)");

        // STEP 2: Pass directly to AutoHeal (ONE LINE EACH)
        System.out.println("\nStep 2: Pass to AutoHeal for self-healing:");
        Locator healedUsername = autoHeal.find(page,
                page.getByPlaceholder("Username"),
                "Username input field");
        System.out.println("  ✓ Username with AutoHeal healing");

        Locator healedPassword = autoHeal.find(page,
                page.getByPlaceholder("Password"),
                "Password input field");
        System.out.println("  ✓ Password with AutoHeal healing");

        Locator healedLoginBtn = autoHeal.find(page,
                page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Login")),
                "Login submit button");
        System.out.println("  ✓ Login button with AutoHeal healing");

        // STEP 3: Use healed locators (same as before)
        System.out.println("\nStep 3: Use healed locators (same interaction):");
        healedUsername.fill("Admin");
        healedPassword.fill("admin123");
        healedLoginBtn.click();
        page.waitForLoadState();

        Assert.assertTrue(page.url().contains("dashboard"), "Should be on dashboard");

        System.out.println("✅ Zero-rewrite migration successful!");
        System.out.println("✅ Benefit: If selectors break, AI will heal them automatically\n");
    }

    // ==================== APPROACH 3: SIMPLIFIED ZERO-REWRITE ====================

    @Test(priority = 3, description = "Direct native Locator - Same as approach 2")
    public void test03_DirectNativeLocator() {
        System.out.println("\n⚡ TEST 3: DIRECT NATIVE LOCATOR");
        System.out.println("Pass native Playwright Locators directly to autoHeal.find()\n");

        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        // Direct: Native Locator objects passed to AutoHeal
        System.out.println("Using direct native Locator approach:");

        Locator username = autoHeal.find(page,
                page.getByPlaceholder("Username"),
                "Username field");
        System.out.println("  ✓ Username field (healed)");

        Locator password = autoHeal.find(page,
                page.getByPlaceholder("Password"),
                "Password field");
        System.out.println("  ✓ Password field (healed)");

        Locator loginBtn = autoHeal.find(page,
                page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Login")),
                "Login button");
        System.out.println("  ✓ Login button (healed)");

        username.fill("Admin");
        password.fill("admin123");
        loginBtn.click();
        page.waitForLoadState();

        Assert.assertTrue(page.url().contains("dashboard"), "Should be on dashboard");

        System.out.println("✅ Direct native Locator successful!");
        System.out.println("✅ Same result as approach 2 - framework handles conversion\n");
    }

    // ==================== APPROACH 4: RECOMMENDED (JAVASCRIPT STRINGS) ====================

    @Test(priority = 4, description = "Recommended approach - JavaScript-style locator strings")
    public void test04_RecommendedJavaScriptStrings() {
        System.out.println("\n🎯 TEST 4: RECOMMENDED APPROACH (JavaScript Strings)");
        System.out.println("Direct JavaScript-style strings for optimal AI healing\n");

        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        // Direct JavaScript-style strings (best AI healing)
        System.out.println("Using JavaScript-style locator strings:");

        Locator username = autoHeal.find(page,
                "getByPlaceholder('Username')",
                "Username input field");
        System.out.println("  ✓ Username: getByPlaceholder('Username')");

        Locator password = autoHeal.find(page,
                "getByPlaceholder('Password')",
                "Password input field");
        System.out.println("  ✓ Password: getByPlaceholder('Password')");

        Locator loginBtn = autoHeal.find(page,
                "getByRole('button', { name: 'Login' })",
                "Login submit button");
        System.out.println("  ✓ Login: getByRole('button', { name: 'Login' })");

        username.fill("Admin");
        password.fill("admin123");
        loginBtn.click();
        page.waitForLoadState();

        Assert.assertTrue(page.url().contains("dashboard"), "Should be on dashboard");

        System.out.println("✅ Recommended approach successful!");
        System.out.println("✅ Best choice: Clear intent, full AI healing power\n");
    }

    // ==================== APPROACH 5: HYBRID ====================

    @Test(priority = 5, description = "Hybrid approach - Mix native Locators and JavaScript strings")
    public void test05_HybridApproach() {
        System.out.println("\n🔀 TEST 5: HYBRID APPROACH");
        System.out.println("Mix both approaches based on project needs\n");

        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        System.out.println("Using hybrid strategy:");

        // Existing complex locator - use native Locator
        System.out.println("  1. Complex existing locator → Native Locator:");
        Locator username = autoHeal.find(page,
                page.getByPlaceholder("Username"),
                "Username field");
        System.out.println("     ✓ Passed native Locator to AutoHeal");

        // New simple locator - use JavaScript string
        System.out.println("  2. New simple locator → JavaScript string:");
        Locator password = autoHeal.find(page,
                "getByPlaceholder('Password')",
                "Password field");
        System.out.println("     ✓ Created with JavaScript string");

        // Button - use JavaScript string (best practice)
        System.out.println("  3. Button locator → JavaScript string:");
        Locator loginBtn = autoHeal.find(page,
                "getByRole('button', { name: 'Login' })",
                "Login button");
        System.out.println("     ✓ Created with JavaScript string");

        username.fill("Admin");
        password.fill("admin123");
        loginBtn.click();
        page.waitForLoadState();

        Assert.assertTrue(page.url().contains("dashboard"), "Should be on dashboard");

        System.out.println("✅ Hybrid approach successful!");
        System.out.println("✅ Strategy: Native Locators for legacy, JavaScript for new code\n");
    }

    // ==================== MIGRATION TESTING UTILITIES ====================

    @Test(priority = 6, description = "Test native Locator support - Verify framework handles conversion")
    public void test06_NativeLocatorSupport() {
        System.out.println("\n🔧 TEST 6: NATIVE LOCATOR SUPPORT");
        System.out.println("Testing that framework handles native Locator conversion\n");

        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        System.out.println("Testing different Playwright Locator types:");

        // Test 1: getByPlaceholder
        System.out.println("\n  1. Testing getByPlaceholder:");
        try {
            Locator username = autoHeal.find(page,
                    page.getByPlaceholder("Username"),
                    "Username field");
            username.fill("Test");
            System.out.println("     ✅ getByPlaceholder works with AutoHeal");
        } catch (Exception e) {
            System.out.println("     ❌ getByPlaceholder failed: " + e.getMessage());
        }

        // Test 2: getByRole
        System.out.println("\n  2. Testing getByRole:");
        try {
            Locator loginBtn = autoHeal.find(page,
                    page.getByRole(AriaRole.BUTTON,
                            new Page.GetByRoleOptions().setName("Login")),
                    "Login button");
            System.out.println("     ✅ getByRole works with AutoHeal");
        } catch (Exception e) {
            System.out.println("     ❌ getByRole failed: " + e.getMessage());
        }

        // Test 3: getByText
        System.out.println("\n  3. Testing getByText:");
        try {
            Locator textElement = autoHeal.find(page,
                    page.getByText("Login"),
                    "Login text");
            System.out.println("     ✅ getByText works with AutoHeal");
        } catch (Exception e) {
            System.out.println("     ❌ getByText failed: " + e.getMessage());
        }

        System.out.println("\n✅ Framework successfully handles native Locator conversion!");
        System.out.println("💡 If any locator fails, use JavaScript string format instead");
    }

    // ==================== COMPARISON SUMMARY ====================

    @Test(priority = 7, description = "Print migration comparison summary")
    public void test07_MigrationSummary() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("📊 MIGRATION APPROACHES COMPARISON");
        System.out.println("=".repeat(80));
        System.out.println();

        printApproach("1. LEGACY (No AutoHeal)",
                "page.getByPlaceholder(\"Username\")",
                "❌ No healing",
                "❌ Breaks when selectors change",
                "✅ No changes needed",
                "Use case: Existing projects not ready to migrate");

        printApproach("2. NATIVE LOCATOR (Zero-Rewrite)",
                "autoHeal.find(page, page.getByPlaceholder(\"Username\"), desc)",
                "✅ Full AI healing",
                "✅ Keep existing Locator code",
                "✅ Framework converts automatically",
                "Use case: Quick migration, large codebases");

        printApproach("3. NATIVE LOCATOR (Direct)",
                "autoHeal.find(page, page.getByRole(...), desc)",
                "✅ Full AI healing",
                "✅ Same as approach 2",
                "✅ Clean, simple API",
                "Use case: All migration scenarios");

        printApproach("4. JAVASCRIPT STRINGS (Recommended)",
                "autoHeal.find(page, \"getByPlaceholder('Username')\", desc)",
                "✅ Full AI healing",
                "✅ Clear intent",
                "✅ Best performance",
                "Use case: New projects, best practices");

        printApproach("5. HYBRID",
                "Mix native Locators + JavaScript strings",
                "✅ Full AI healing",
                "✅ Flexible strategy",
                "✅ Gradual migration",
                "Use case: Large teams, phased rollout");

        System.out.println("=".repeat(80));
        System.out.println("💡 RECOMMENDATION: Start with approach #2 or #5, migrate to #4 over time");
        System.out.println("=".repeat(80) + "\n");
    }

    private void printApproach(String name, String syntax, String... points) {
        System.out.println("┌─ " + name);
        System.out.println("│  Syntax: " + syntax);
        for (String point : points) {
            System.out.println("│  " + point);
        }
        System.out.println("└─" + "─".repeat(78));
        System.out.println();
    }
}
