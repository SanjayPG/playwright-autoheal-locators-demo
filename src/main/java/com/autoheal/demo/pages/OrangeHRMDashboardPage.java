package com.autoheal.demo.pages;

import com.autoheal.AutoHealLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page Object for OrangeHRM Dashboard Page
 * Represents the main dashboard after successful login
 * Follows Playwright best practices with Locator objects initialized in constructor
 */
public class OrangeHRMDashboardPage extends BasePage {
    private static final Logger logger = LoggerFactory.getLogger(OrangeHRMDashboardPage.class);

    // Locators - initialized in constructor following Playwright best practices
    private final Locator dashboardHeader;
    private final Locator userDropdown;
    private final Locator userDropdownName;

    // Navigation menu locators - some with intentionally wrong selectors
    private final Locator adminMenu;
    private final Locator pimMenu;
    private final Locator leaveMenu;
    private final Locator timeMenu;

    // Dashboard widget locators
    private final Locator timeAtWorkWidget;
    private final Locator myActionsWidget;
    private final Locator quickLaunchWidget;

    /**
     * Constructor - Initializes all locators following Playwright best practices
     *
     * Demonstrates AutoHeal with intentionally WRONG locators:
     * - Admin menu link uses WRONG name (AutoHeal will fix)
     *
     * @param page     Playwright Page object
     * @param autoHeal AutoHealLocator instance
     */
    public OrangeHRMDashboardPage(Page page, AutoHealLocator autoHeal) {
        super(page, autoHeal);

        // Priority #2: getByRole for heading
        this.dashboardHeader = page.getByRole(AriaRole.HEADING,
            new Page.GetByRoleOptions().setName("Dashboard"));

        // Priority #6: CSS selector for user dropdown (no semantic alternative available)
        this.userDropdown = page.locator(".oxd-userdropdown-tab");
        this.userDropdownName = page.locator(".oxd-userdropdown-name");

        // Priority #2: getByRole for navigation links (ARIA LINK role)
        // Admin menu has intentionally WRONG name to demonstrate AutoHeal
        this.adminMenu = page.getByRole(AriaRole.LINK,
            new Page.GetByRoleOptions().setName("Admin-WRONG"));  // WRONG! Should be "Admin"

        this.pimMenu = page.getByRole(AriaRole.LINK,
            new Page.GetByRoleOptions().setName("PIM"));

        this.leaveMenu = page.getByRole(AriaRole.LINK,
            new Page.GetByRoleOptions().setName("Leave"));

        this.timeMenu = page.getByRole(AriaRole.LINK,
            new Page.GetByRoleOptions().setName("Time"));

        // Priority #5: getByText for widgets (using text content)
        this.timeAtWorkWidget = page.getByText("Time at Work");
        this.myActionsWidget = page.getByText("My Actions");
        this.quickLaunchWidget = page.getByText("Quick Launch");
    }

    /**
     * Get the dashboard header text
     *
     * @return Dashboard header text
     */
    public String getDashboardHeaderText() {
        return getText(dashboardHeader, "Dashboard header title");
    }

    /**
     * Check if dashboard header is displayed
     *
     * @return true if dashboard header is visible, false otherwise
     */
    public boolean isDashboardHeaderDisplayed() {
        return isVisible(dashboardHeader, "Dashboard header");
    }

    /**
     * Get the logged-in user's name from dropdown
     *
     * @return User's name
     */
    public String getUserName() {
        return getText(userDropdownName, "User dropdown name in header");
    }

    /**
     * Click on user dropdown menu
     */
    public void clickUserDropdown() {
        click(userDropdown, "User dropdown menu in header");
    }

    /**
     * Navigate to Admin module
     * AutoHeal will heal the wrong selector
     */
    public void navigateToAdmin() {
        logger.info("Navigating to Admin module");
        click(adminMenu, "Admin menu link in main navigation");
    }

    /**
     * Navigate to PIM module
     */
    public void navigateToPIM() {
        logger.info("Navigating to PIM module");
        click(pimMenu, "PIM menu link in main navigation");
    }

    /**
     * Navigate to Leave module
     */
    public void navigateToLeave() {
        logger.info("Navigating to Leave module");
        click(leaveMenu, "Leave menu link in main navigation");
    }

    /**
     * Navigate to Time module
     */
    public void navigateToTime() {
        logger.info("Navigating to Time module");
        click(timeMenu, "Time menu link in main navigation");
    }

    /**
     * Check if Time at Work widget is displayed
     *
     * @return true if widget is visible, false otherwise
     */
    public boolean isTimeAtWorkWidgetDisplayed() {
        return isVisible(timeAtWorkWidget, "Time at Work widget on dashboard");
    }

    /**
     * Check if My Actions widget is displayed
     *
     * @return true if widget is visible, false otherwise
     */
    public boolean isMyActionsWidgetDisplayed() {
        return isVisible(myActionsWidget, "My Actions widget on dashboard");
    }

    /**
     * Check if Quick Launch widget is displayed
     *
     * @return true if widget is visible, false otherwise
     */
    public boolean isQuickLaunchWidgetDisplayed() {
        return isVisible(quickLaunchWidget, "Quick Launch widget on dashboard");
    }

    /**
     * Check if the dashboard page is fully loaded
     *
     * @return true if key dashboard elements are present, false otherwise
     */
    @Override
    public boolean isPageLoaded() {
        return isDashboardHeaderDisplayed() &&
                isVisible(userDropdown, "User dropdown menu");
    }
}
