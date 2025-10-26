package com.autoheal.demo;

import com.autoheal.AutoHealLocator;
import com.autoheal.demo.utils.AutoHealManager;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.*;
import org.testng.Assert;

/**
 * Minimal OrangeHRM Demo - Shows simplest possible AutoHeal setup
 *
 * AutoHeal is a Java wrapper that adds AI-powered self-healing to Playwright Java tests.
 * Simply wrap your existing Playwright Locator objects with autoHeal.find() for automatic healing.
 *
 * This demo uses createMinimalAutoHeal() which only requires:
 * - GEMINI_API_KEY environment variable
 * - Everything else uses framework defaults
 *
 * Key Feature: Use native Java Playwright Locators (no string conversion needed!)
 * Example: autoHeal.find(page, page.getByPlaceholder("Username"), "Username field")
 *
 * Quick start:
 * 1. Set environment: set GEMINI_API_KEY=your-key
 * 2. Run: mvn test -Dtest=OrangeHRMMinimalDemo
 *
 * @author AutoHeal Framework
 * @version 1.0.0
 */
public class OrangeHRMMinimalDemo {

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
                .setSlowMo(600));
        System.out.println("\n🚀 MINIMAL ORANGEHRM PLAYWRIGHT AUTOHEAL DEMO");
        System.out.println("Using minimal configuration with defaults\n");
    }

    @AfterSuite
    public void tearDownSuite() {
        // Shutdown AutoHeal to generate reports
        if (autoHeal != null) {
            System.out.println("🔄 Shutting down AutoHeal and generating reports...");
            autoHeal.shutdown();
            System.out.println("✅ Reports generated!");
        }

        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        System.out.println("\n✅ MINIMAL DEMO COMPLETED\n");
    }

    @BeforeMethod
    public void setUp() {
        page = browser.newPage();
        page.setDefaultTimeout(30000);

        // MINIMAL SETUP: Just create with defaults!
        // Only requires GEMINI_API_KEY environment variable
        autoHeal = AutoHealManager.createMinimalAutoHeal(page);
    }

    @AfterMethod
    public void tearDown() {
        if (page != null) page.close();
    }

    @Test(description = "Minimal login test with AutoHeal and native Java Playwright locators")
    public void testMinimalLogin() {
        System.out.println("\n🔐 Testing Login with Minimal AutoHeal Setup + Native Java Playwright Locators");

        // Navigate
        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        // Using native Java Playwright locators - AutoHeal will handle if they break
        Locator usernameField = autoHeal.find(
                page,
                page.getByPlaceholder("Username_Wrong"), // Intentionally wrong to demonstrate healing
                "Username input field with placeholder"
        );
        usernameField.fill("Admin");

        // Find password using native Java Playwright locator
        Locator passwordField = autoHeal.find(
                page,
                page.getByPlaceholder("Password"),
                "Password input field with placeholder"
        );
        passwordField.fill("admin123");

        // Find login button using native Java Playwright role locator
        Locator loginButton = autoHeal.find(
                page,
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")),
                "Login button with accessible role"
        );
        loginButton.click();
        page.waitForLoadState();

        // Verify login success
        Assert.assertTrue(page.url().contains("dashboard"), "Should be on dashboard");

        System.out.println("✅ Login successful with minimal setup + native Java Playwright locators!");
    }

    @Test(description = "Navigate to PIM module using native Java Playwright locators")
    public void testNavigateToPIM() {
        System.out.println("\n👥 Testing PIM Navigation with Native Java Playwright Locators");

        // Login first using native Java Playwright locators
        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        autoHeal.find(page, page.getByPlaceholder("Username"), "Username").fill("Admin");
        autoHeal.find(page, page.getByPlaceholder("Password"), "Password").fill("admin123");
        autoHeal.find(
                page,
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")),
                "Login button with accessible role"
        ).click();

        page.waitForLoadState();

        // Navigate to PIM using native Java Playwright link locator
        Locator pimMenu = autoHeal.find(page,
                page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("PIM")),
                "PIM menu link");
        pimMenu.click();
        page.waitForLoadState();

        // Verify navigation
        Assert.assertTrue(page.url().contains("pim"), "Should be on PIM page");

        System.out.println("✅ PIM navigation successful with native Java Playwright locators!");
    }
}
