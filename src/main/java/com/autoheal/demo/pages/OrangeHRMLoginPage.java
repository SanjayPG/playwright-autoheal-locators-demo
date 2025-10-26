package com.autoheal.demo.pages;

import com.autoheal.AutoHealLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page Object for OrangeHRM Login Page
 * Demonstrates AutoHeal self-healing with intentionally wrong selectors
 * Follows Playwright best practices with Locator objects initialized in constructor
 */
public class OrangeHRMLoginPage extends BasePage {
    private static final Logger logger = LoggerFactory.getLogger(OrangeHRMLoginPage.class);

    // Locators - initialized in constructor following Playwright best practices
    private final Locator usernameField;
    private final Locator passwordField;
    private final Locator loginButton;
    private final Locator dashboardHeader;
    private final Locator errorAlert;
    private final Locator companyLogo;

    /**
     * Constructor - Initializes all locators following Playwright best practices
     *
     * Demonstrates AutoHeal with intentionally WRONG locators:
     * - Uses WRONG placeholder text (AutoHeal will fix)
     * - Uses WRONG button name (AutoHeal will fix)
     *
     * @param page     Playwright Page object
     * @param autoHeal AutoHealLocator instance
     */
    public OrangeHRMLoginPage(Page page, AutoHealLocator autoHeal) {
        super(page, autoHeal);

        // Priority #4: getByPlaceholder (following Playwright locator priority)
        // Using intentionally WRONG placeholder values to demonstrate AutoHeal
        this.usernameField = page.getByPlaceholder("Username-WRONG");  // WRONG! Should be "Username"
        this.passwordField = page.getByPlaceholder("Password-WRONG");  // WRONG! Should be "Password"

        // Priority #2: getByRole (following Playwright locator priority)
        // Using intentionally WRONG button name to demonstrate AutoHeal
        this.loginButton = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Submit-WRONG"));  // WRONG! Should be "Login"

        // Verification elements using proper Playwright locators
        // Priority #2: getByRole for heading
        this.dashboardHeader = page.getByRole(AriaRole.HEADING,
            new Page.GetByRoleOptions().setName("Dashboard"));

        // Priority #5: getByText for error message
        this.errorAlert = page.getByText("Invalid credentials",
            new Page.GetByTextOptions().setExact(false));

        // Priority #3: getByAltText for logo
        this.companyLogo = page.getByAltText("company-branding");
    }

    /**
     * Perform login with username and password
     * AutoHeal will heal the wrong selectors automatically
     *
     * @param username Username to login with
     * @param password Password to login with
     */
    public void login(String username, String password) {
        logger.info("Performing OrangeHRM login with username: {}", username);
        fill(usernameField, username, "Username input field on login page");
        fill(passwordField, password, "Password input field on login page");
        click(loginButton, "Login submit button on login page");
    }

    /**
     * Check if dashboard is displayed after successful login
     *
     * @return true if dashboard is displayed, false otherwise
     */
    public boolean isDashboardDisplayed() {
        try {
            // Wait a bit for navigation
            page.waitForTimeout(2000);
            return isVisible(dashboardHeader, "Dashboard header after successful login");
        } catch (Exception e) {
            logger.debug("Dashboard not displayed");
            return false;
        }
    }

    /**
     * Get the dashboard header text
     *
     * @return Dashboard header text, or null if not displayed
     */
    public String getDashboardHeaderText() {
        if (isDashboardDisplayed()) {
            return getText(dashboardHeader, "Dashboard header text");
        }
        return null;
    }

    /**
     * Check if error message is displayed (for invalid login)
     *
     * @return true if error is displayed, false otherwise
     */
    public boolean isErrorDisplayed() {
        return isPresent(errorAlert, "Error alert message for invalid login");
    }

    /**
     * Get the error message text
     *
     * @return Error message text, or null if not displayed
     */
    public String getErrorMessage() {
        if (isErrorDisplayed()) {
            return getText(errorAlert, "Error alert message text");
        }
        return null;
    }

    /**
     * Check if the login page logo is displayed
     *
     * @return true if logo is displayed, false otherwise
     */
    public boolean isLogoDisplayed() {
        return isVisible(companyLogo, "Company logo on login page");
    }

    /**
     * Check if the login page is fully loaded
     *
     * @return true if all key elements are present, false otherwise
     */
    @Override
    public boolean isPageLoaded() {
        return isVisible(usernameField, "Username field") &&
                isVisible(passwordField, "Password field") &&
                isVisible(loginButton, "Login button");
    }
}
