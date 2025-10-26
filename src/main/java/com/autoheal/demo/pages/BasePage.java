package com.autoheal.demo.pages;

import com.autoheal.AutoHealLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base Page Object for Playwright with AutoHeal integration
 * Follows Playwright best practices:
 * - Uses Locator objects (not String selectors)
 * - Locators initialized in constructors of subclasses
 * - Supports both getBy methods and CSS selectors
 * - Provides AutoHeal wrapper for self-healing capabilities
 */
public abstract class BasePage {
    private static final Logger logger = LoggerFactory.getLogger(BasePage.class);

    protected final Page page;
    protected final AutoHealLocator autoHeal;

    /**
     * Constructor
     *
     * @param page     Playwright Page object
     * @param autoHeal AutoHealLocator instance for self-healing
     */
    public BasePage(Page page, AutoHealLocator autoHeal) {
        this.page = page;
        this.autoHeal = autoHeal;
    }

    /**
     * Wrap a Locator with AutoHeal support
     * This is the RECOMMENDED approach - pass Locator objects directly
     *
     * @param locator     Playwright Locator (from getByRole, getByLabel, etc.)
     * @param description Human-readable description for AI healing
     * @return Healed Locator that can be used for actions
     */
    protected Locator withAutoHeal(Locator locator, String description) {
        return autoHeal.find(page, locator, description);
    }

    /**
     * Click on an element with AutoHeal support
     * Accepts a Playwright Locator directly
     *
     * @param locator     Playwright Locator
     * @param description Human-readable description for AI healing
     */
    protected void click(Locator locator, String description) {
        logger.info("Clicking on: {}", description);
        try {
            Locator healedLocator = autoHeal.find(page, locator, description);
            healedLocator.click();
            logger.debug("Successfully clicked: {}", description);
        } catch (Exception e) {
            logger.error("Failed to click: {}", description, e);
            throw e;
        }
    }

    /**
     * Type text into an input field with AutoHeal support
     * Accepts a Playwright Locator directly
     *
     * @param locator     Playwright Locator
     * @param text        Text to type
     * @param description Human-readable description for AI healing
     */
    protected void fill(Locator locator, String text, String description) {
        logger.info("Filling text into: {}", description);
        try {
            Locator healedLocator = autoHeal.find(page, locator, description);
            healedLocator.fill(text);
            logger.debug("Successfully filled text into: {}", description);
        } catch (Exception e) {
            logger.error("Failed to fill text into: {}", description, e);
            throw e;
        }
    }

    /**
     * Get text content of an element with AutoHeal support
     * Accepts a Playwright Locator directly
     *
     * @param locator     Playwright Locator
     * @param description Human-readable description for AI healing
     * @return Text content of the element
     */
    protected String getText(Locator locator, String description) {
        logger.info("Getting text from: {}", description);
        try {
            Locator healedLocator = autoHeal.find(page, locator, description);
            String text = healedLocator.textContent();
            logger.debug("Got text from {}: {}", description, text);
            return text;
        } catch (Exception e) {
            logger.error("Failed to get text from: {}", description, e);
            throw e;
        }
    }

    /**
     * Check if an element is visible with AutoHeal support
     * Accepts a Playwright Locator directly
     *
     * @param locator     Playwright Locator
     * @param description Human-readable description for AI healing
     * @return true if element is visible, false otherwise
     */
    protected boolean isVisible(Locator locator, String description) {
        logger.info("Checking if visible: {}", description);
        try {
            Locator healedLocator = autoHeal.find(page, locator, description);
            boolean visible = healedLocator.isVisible();
            logger.debug("{} is visible: {}", description, visible);
            return visible;
        } catch (Exception e) {
            logger.debug("{} is not visible", description);
            return false;
        }
    }

    /**
     * Check if an element is present (exists in DOM) with AutoHeal support
     * Accepts a Playwright Locator directly
     *
     * @param locator     Playwright Locator
     * @param description Human-readable description for AI healing
     * @return true if element exists in DOM, false otherwise
     */
    protected boolean isPresent(Locator locator, String description) {
        logger.info("Checking if present: {}", description);
        try {
            Locator healedLocator = autoHeal.find(page, locator, description);
            return healedLocator.count() > 0;
        } catch (Exception e) {
            logger.debug("{} is not present", description);
            return false;
        }
    }

    /**
     * Wait for an element to be visible
     * Accepts a Playwright Locator directly
     *
     * @param locator     Playwright Locator
     * @param description Human-readable description for AI healing
     */
    protected void waitForVisible(Locator locator, String description) {
        logger.info("Waiting for visibility: {}", description);
        try {
            Locator healedLocator = autoHeal.find(page, locator, description);
            healedLocator.waitFor();
            logger.debug("{} is now visible", description);
        } catch (Exception e) {
            logger.error("Timeout waiting for: {}", description, e);
            throw e;
        }
    }

    /**
     * Get the current page title
     *
     * @return Page title
     */
    protected String getPageTitle() {
        return page.title();
    }

    /**
     * Get the current page URL
     *
     * @return Current URL
     */
    protected String getCurrentUrl() {
        return page.url();
    }

    /**
     * Navigate to a URL
     *
     * @param url URL to navigate to
     */
    protected void navigateTo(String url) {
        logger.info("Navigating to: {}", url);
        page.navigate(url);
    }

    /**
     * Abstract method to check if page is loaded
     * Subclasses should implement this to verify page-specific elements
     *
     * @return true if page is loaded, false otherwise
     */
    public abstract boolean isPageLoaded();
}
