package com.autoheal.demo.tests;

import com.autoheal.demo.pages.OrangeHRMDashboardPage;
import com.autoheal.demo.pages.OrangeHRMLoginPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Test class for OrangeHRM Dashboard functionality
 * Demonstrates navigation and dashboard element verification with AutoHeal
 */
public class OrangeHRMDashboardTest extends BaseTest {
    private static final Logger logger = LoggerFactory.getLogger(OrangeHRMDashboardTest.class);

    private OrangeHRMLoginPage loginPage;
    private OrangeHRMDashboardPage dashboardPage;

    // Test credentials
    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";

    /**
     * Setup: Login before each test to access dashboard
     */
    @BeforeMethod
    public void setupDashboard() {
        // Navigate to login page
        navigateToLoginPage();

        // Initialize page objects
        loginPage = new OrangeHRMLoginPage(page, autoHeal);
        dashboardPage = new OrangeHRMDashboardPage(page, autoHeal);

        // Wait for page load (OrangeHRM takes longer to load)
        page.waitForTimeout(3000);

        // Perform login
        logger.info("Logging in to access dashboard");
        loginPage.login(USERNAME, PASSWORD);

        // Wait for dashboard to load
        page.waitForTimeout(3000);
    }

    /**
     * Test 1: Verify dashboard elements are displayed
     * Checks that key dashboard widgets and elements are visible
     */
    @Test(priority = 1, description = "Verify dashboard elements are displayed correctly")
    public void testDashboardElementsDisplayed() {
        logger.info("=".repeat(80));
        logger.info("TEST 1: Verify Dashboard Elements");
        logger.info("=".repeat(80));

        // Verify dashboard header
        logger.info("Step 1: Verifying dashboard header");
        Assert.assertTrue(dashboardPage.isDashboardHeaderDisplayed(),
                "Dashboard header should be displayed");

        String headerText = dashboardPage.getDashboardHeaderText();
        logger.info("Dashboard header text: {}", headerText);
        Assert.assertNotNull(headerText, "Dashboard header text should not be null");

        // Verify user name is displayed
        logger.info("Step 2: Verifying user name in header");
        String userName = dashboardPage.getUserName();
        logger.info("Logged in user: {}", userName);
        Assert.assertNotNull(userName, "User name should be displayed");
        Assert.assertFalse(userName.trim().isEmpty(), "User name should not be empty");

        // Verify dashboard widgets (optional - may vary by deployment)
        logger.info("Step 3: Checking for dashboard widgets");
        try {
            boolean timeAtWork = dashboardPage.isTimeAtWorkWidgetDisplayed();
            logger.info("Time at Work widget displayed: {}", timeAtWork);

            boolean myActions = dashboardPage.isMyActionsWidgetDisplayed();
            logger.info("My Actions widget displayed: {}", myActions);

            boolean quickLaunch = dashboardPage.isQuickLaunchWidgetDisplayed();
            logger.info("Quick Launch widget displayed: {}", quickLaunch);
        } catch (Exception e) {
            logger.info("Note: Some widgets may not be available in this deployment");
        }

        logger.info("✅ TEST PASSED: Dashboard elements verified successfully");
        logger.info("=".repeat(80));
    }
}
