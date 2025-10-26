package com.autoheal.demo.tests;

import com.autoheal.demo.pages.OrangeHRMLoginPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Test class for OrangeHRM Login functionality
 * Demonstrates AutoHeal self-healing with intentionally wrong selectors
 */
public class OrangeHRMLoginTest extends BaseTest {
    private static final Logger logger = LoggerFactory.getLogger(OrangeHRMLoginTest.class);

    private OrangeHRMLoginPage loginPage;

    // Test credentials (public demo credentials)
    private static final String VALID_USERNAME = "Admin";
    private static final String VALID_PASSWORD = "admin123";
    private static final String INVALID_USERNAME = "InvalidUser";
    private static final String INVALID_PASSWORD = "wrongpassword";

    /**
     * Setup login page before each test
     */
    @BeforeMethod
    public void setupLoginPage() {
        navigateToLoginPage();
        loginPage = new OrangeHRMLoginPage(page, autoHeal);

        // Wait for page to be fully loaded (OrangeHRM takes longer to load)
        page.waitForTimeout(3000);
    }

    /**
     * Test 1: Successful login with valid credentials
     * Verifies that user can login and is redirected to dashboard
     */
    @Test(priority = 1, description = "Verify successful login with valid credentials")
    public void testSuccessfulLogin() {
        logger.info("=".repeat(80));
        logger.info("TEST 1: Successful Login with Valid Credentials");
        logger.info("=".repeat(80));

        // Perform login
        logger.info("Step 1: Entering credentials");
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);

        // Verify dashboard is displayed
        logger.info("Step 2: Verifying dashboard is displayed");
        Assert.assertTrue(loginPage.isDashboardDisplayed(),
                "Dashboard should be displayed after successful login");

        // Verify dashboard header (accepts both English "Dashboard" and French "Tableau de bord")
        String headerText = loginPage.getDashboardHeaderText();
        logger.info("Step 3: Dashboard header text: {}", headerText);
        Assert.assertNotNull(headerText, "Dashboard header text should not be null");
        Assert.assertTrue(headerText.contains("Dashboard") || headerText.contains("Tableau"),
                "Dashboard header should contain 'Dashboard' (English) or 'Tableau' (French)");

        logger.info("✅ TEST PASSED: Successfully logged in and verified dashboard");
        logger.info("=".repeat(80));
    }

    /**
     * Test 2: Failed login with invalid credentials
     * Verifies that error message is displayed for invalid credentials
     */
    @Test(priority = 2, description = "Verify login failure with invalid credentials")
    public void testInvalidLogin() {
        logger.info("=".repeat(80));
        logger.info("TEST 2: Failed Login with Invalid Credentials");
        logger.info("=".repeat(80));

        // Attempt login with invalid credentials
        logger.info("Step 1: Entering invalid credentials");
        loginPage.login(INVALID_USERNAME, INVALID_PASSWORD);

        // Wait for error message
        page.waitForTimeout(2000);

        // Verify error message is displayed
        logger.info("Step 2: Verifying error message is displayed");
        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be displayed for invalid credentials");

        // Verify error message text
        String errorMessage = loginPage.getErrorMessage();
        logger.info("Step 3: Error message text: {}", errorMessage);
        Assert.assertNotNull(errorMessage, "Error message text should not be null");
        Assert.assertTrue(errorMessage.contains("Invalid") || errorMessage.contains("credentials"),
                "Error message should indicate invalid credentials");

        logger.info("✅ TEST PASSED: Login failed as expected with error message displayed");
        logger.info("=".repeat(80));
    }
}
