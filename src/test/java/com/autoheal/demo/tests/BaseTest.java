package com.autoheal.demo.tests;

import com.autoheal.AutoHealLocator;
import com.autoheal.demo.utils.AutoHealManager;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

/**
 * Base Test class for all Playwright tests with AutoHeal integration
 * Updated to create fresh browser context per test to avoid session persistence issues
 * - AutoHeal created ONCE in @BeforeClass (cache persists across tests)
 * - Browser created ONCE in @BeforeClass
 * - BrowserContext recreated in @BeforeMethod (fresh session per test)
 */
public abstract class BaseTest {
    private static final Logger logger = LoggerFactory.getLogger(BaseTest.class);

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;
    protected AutoHealLocator autoHeal;

    // OrangeHRM demo site URL
    protected static final String BASE_URL = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

    /**
     * Setup Playwright, browser, and AutoHeal ONCE for all tests in the class
     * Browser and AutoHeal are created once and reused
     * Context and Page will be recreated per test in @BeforeMethod
     */
    @BeforeClass
    public void setupClass() {
        logger.info("========================================");
        logger.info("Setting up test class: {}", this.getClass().getSimpleName());
        logger.info("========================================");

        // Initialize Playwright
        playwright = Playwright.create();

        // Launch browser (headless=false to see the automation)
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false)
                .setSlowMo(500));  // Slow down by 500ms to see actions

        logger.info("✅ Browser created for {}", this.getClass().getSimpleName());

        // Note: Context and Page will be created in @BeforeMethod for test isolation
    }

    /**
     * Create fresh browser context and page before each test method
     * This ensures complete session isolation between tests
     * AutoHeal cache persists across tests (tied to AutoHeal instance, not browser context)
     */
    @BeforeMethod
    public void setupTest() {
        logger.info("----------------------------------------");
        logger.info("Setting up fresh browser context for test");
        logger.info("----------------------------------------");

        // Create fresh browser context with English locale
        context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(null)
                .setLocale("en-US"));

        // Create new page
        page = context.newPage();

        logger.info("✅ Fresh browser context and page created");

        // Create or update AutoHeal instance for this test
        // AutoHeal is recreated per test but uses persistent file cache
        String reportPrefix = this.getClass().getSimpleName() + "_AutoHeal";
        autoHeal = AutoHealManager.createFullAutoHeal(page, reportPrefix);

        logger.info("✅ AutoHeal initialized (cache will be reused if available)");
    }

    /**
     * Cleanup after each test method
     * Closes the context and page to ensure clean state for next test
     */
    @AfterMethod
    public void teardownTest() {
        logger.info("----------------------------------------");
        logger.info("Cleaning up after test");
        logger.info("----------------------------------------");

        // Shutdown AutoHeal (saves cache to file)
        if (autoHeal != null) {
            try {
                autoHeal.shutdown();
                logger.info("✅ AutoHeal shutdown complete - cache saved to file");
            } catch (Exception e) {
                logger.error("❌ Error during AutoHeal shutdown", e);
            }
        }

        // Close page and context
        if (page != null) {
            page.close();
            logger.info("✅ Page closed");
        }
        if (context != null) {
            context.close();
            logger.info("✅ Browser context closed");
        }
    }

    /**
     * Cleanup after all tests in the class
     */
    @AfterClass
    public void teardownClass() {
        logger.info("========================================");
        logger.info("Tearing down test class: {}", this.getClass().getSimpleName());
        logger.info("========================================");

        // Close browser and playwright (page and context already closed in @AfterMethod)
        if (browser != null) {
            browser.close();
            logger.info("✅ Browser closed");
        }
        if (playwright != null) {
            playwright.close();
            logger.info("✅ Playwright closed");
        }

        logger.info("✅ Playwright shutdown complete for {}", this.getClass().getSimpleName());
    }

    /**
     * Navigate to OrangeHRM login page
     */
    protected void navigateToLoginPage() {
        logger.info("🌐 Navigating to: {}", BASE_URL);
        page.navigate(BASE_URL);

        // Wait for page to be fully loaded (including network idle)
        page.waitForLoadState(com.microsoft.playwright.options.LoadState.NETWORKIDLE);

        // Additional wait for OrangeHRM (takes longer to load)
        page.waitForTimeout(2000);

        logger.info("✅ Navigation complete");
    }

    /**
     * Take a screenshot (useful for debugging)
     *
     * @param fileName Screenshot file name
     */
    protected void takeScreenshot(String fileName) {
        try {
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(java.nio.file.Paths.get("screenshots", fileName + ".png"))
                    .setFullPage(true));
            logger.info("📸 Screenshot saved: {}", fileName);
        } catch (Exception e) {
            logger.error("❌ Failed to take screenshot", e);
        }
    }
}
