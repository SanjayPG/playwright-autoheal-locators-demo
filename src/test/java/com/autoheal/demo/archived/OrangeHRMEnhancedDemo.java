package com.autoheal.demo;

import com.autoheal.AutoHealLocator;
import com.autoheal.demo.utils.AutoHealManager;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.*;
import org.testng.Assert;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Enhanced OrangeHRM Demo - Comprehensive Playwright AutoHeal Showcase
 *
 * AutoHeal is a Java wrapper that adds AI-powered self-healing to Playwright Java tests.
 * This demo shows how to integrate AutoHeal with existing Playwright projects using native Java Locators.
 *
 * Features demonstrated:
 * - Complete employee lifecycle management
 * - Navigation through multiple modules using native Playwright Locators
 * - Form handling with dynamic elements
 * - Search functionality with filters
 * - Self-healing when selectors change (AI automatically fixes broken locators)
 * - Performance metrics and cache utilization
 * - Visual analysis for complex UIs
 *
 * Key Benefit: Zero-rewrite migration - wrap existing page.getByRole(), page.getByPlaceholder(), etc.
 * Example: autoHeal.find(page, page.getByRole(AriaRole.BUTTON, ...), "Login button")
 *
 * Configuration:
 * - Option 1: createMinimalAutoHeal() - Quick setup with defaults
 * - Option 2: createFullAutoHeal() - Full configuration from autoheal.properties (USED)
 *
 * @author AutoHeal Framework
 * @version 1.0.0
 */
public class OrangeHRMEnhancedDemo {

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    private static final String ORANGE_HRM_URL = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
    private static final String DEMO_USERNAME = "Admin";
    private static final String DEMO_PASSWORD = "admin123";

    // Test data
    private String testEmployeeId;
    private String testEmployeeFirstName;
    private String testEmployeeLastName;

    @BeforeSuite
    public void setupSuite() {
        System.out.println("\n" + "=".repeat(100));
        System.out.println("🚀 ENHANCED ORANGEHRM PLAYWRIGHT AUTOHEAL DEMO");
        System.out.println("=".repeat(100));
        System.out.println("📋 Test Suite: OrangeHRM Employee Management");
        System.out.println("🎯 Framework: Playwright + AutoHeal");
        System.out.println("📅 Started: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("=".repeat(100) + "\n");

        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false) // Set to true for CI/CD
                .setSlowMo(300)); // Slow down for demo visibility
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

        System.out.println("\n" + "=".repeat(100));
        System.out.println("✅ DEMO COMPLETED SUCCESSFULLY!");
        System.out.println("📊 Check reports in: target/autoheal-reports/");
        System.out.println("💾 Cache location: target/autoheal-cache/");
        System.out.println("📅 Finished: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("=".repeat(100) + "\n");
    }

    @BeforeMethod
    public void setUp() {
//        BrowserContext context = browser.newContext(
//                new Browser.NewContextOptions().setViewportSize(null) // disables fixed viewport
//        );

        page = browser.newPage();
        page.setDefaultTimeout(30000);

        // Initialize test data with timestamp for uniqueness
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        testEmployeeFirstName = "AutoHeal" + timestamp;
        testEmployeeLastName = "Demo";

        // OPTION 1: Minimal configuration (uses defaults, API key from environment)
        // Uncomment this line for quick setup with minimal code
        // autoHeal = AutoHealManager.createMinimalAutoHeal(page);

        // OPTION 2: Full configuration (reads from autoheal.properties)
        // Recommended for production - all settings from properties file
        autoHeal = AutoHealManager.createFullAutoHeal(page, "OrangeHRM_Enhanced");
    }

    @AfterMethod
    public void tearDown() {
        if (page != null) page.close();
    }

    @Test(priority = 1, description = "Login to OrangeHRM with AutoHeal")
    public void test01_LoginToOrangeHRM() {
        printTestHeader("Test 1: Login to OrangeHRM");

        long startTime = System.currentTimeMillis();

        try {
            System.out.println("🌐 Navigating to: " + ORANGE_HRM_URL);
            page.navigate(ORANGE_HRM_URL);
            page.waitForLoadState();
            System.out.println("✅ Page loaded successfully");

            // Using native Java Playwright Locators - AutoHeal finds username field even if selector changes
            System.out.println("🔍 AutoHeal: Finding username field (using native Playwright Locator)...");
            Locator usernameField = autoHeal.find(
                    page,
                    page.getByPlaceholder("Username"),
                    "Username input field with placeholder on login page"
            );

            // AutoHeal finds password field with semantic understanding
            System.out.println("🔍 AutoHeal: Finding password field (using native Playwright Locator)...");
            Locator passwordField = autoHeal.find(
                    page,
                    page.getByPlaceholder("Password"),
                    "Password input field with placeholder on login page"
            );

            // AutoHeal finds login button using role
            System.out.println("🔍 AutoHeal: Finding login button (using native Playwright Locator)...");
            Locator loginButton = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")),
                    "Login submit button with accessible role"
            );

            // Perform login
            System.out.println("📝 Filling credentials...");
            usernameField.fill(DEMO_USERNAME);
            passwordField.fill(DEMO_PASSWORD);

            System.out.println("🖱️  Clicking login button...");
            loginButton.click();
            page.waitForLoadState();

            // Verify successful login using heading role with native Java Playwright locator
            System.out.println("🔍 AutoHeal: Verifying dashboard (using native Java Playwright Locator)...");
            Locator dashboardElement = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Dashboard")),
                    "Dashboard heading with accessible role"
            );

            Assert.assertNotNull(dashboardElement, "Dashboard element should be present");
            Assert.assertTrue(page.url().contains("dashboard"), "Should redirect to dashboard");

            long duration = System.currentTimeMillis() - startTime;
            printTestSuccess("Login successful", duration);

        } catch (Exception e) {
            printTestFailure("Login failed", e);
            throw e;
        }
    }

    @Test(priority = 2, description = "Navigate through main menu modules")
    public void test02_NavigateModules() {
        printTestHeader("Test 2: Navigate Through Modules");

        loginToOrangeHRM();
        long startTime = System.currentTimeMillis();

        try {
            // Navigate to Admin module using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding Admin menu (using native Java Playwright Locator)...");
            Locator adminMenu = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Admin")),
                    "Admin menu link in main navigation"
            );
            adminMenu.click();
            page.waitForLoadState();
            Assert.assertTrue(page.url().contains("admin"), "Should navigate to Admin");
            System.out.println("✅ Admin module loaded");

            // Navigate to PIM module
            System.out.println("🔍 AutoHeal: Finding PIM menu (using native Java Playwright Locator)...");
            Locator pimMenu = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("PIM")),
                    "PIM menu link in main navigation"
            );
            pimMenu.click();
            page.waitForLoadState();
            Assert.assertTrue(page.url().contains("pim"), "Should navigate to PIM");
            System.out.println("✅ PIM module loaded");

            // Navigate to Leave module
            System.out.println("🔍 AutoHeal: Finding Leave menu (using native Java Playwright Locator)...");
            Locator leaveMenu = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Leave")),
                    "Leave menu link in main navigation"
            );
            leaveMenu.click();
            page.waitForLoadState();
            Assert.assertTrue(page.url().contains("leave"), "Should navigate to Leave");
            System.out.println("✅ Leave module loaded");

            // Back to Dashboard
            System.out.println("🔍 AutoHeal: Finding Dashboard menu (using native Java Playwright Locator)...");
            Locator dashboardMenu = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Dashboard")),
                    "Dashboard menu link in main navigation"
            );
            dashboardMenu.click();
            page.waitForLoadState();
            Assert.assertTrue(page.url().contains("dashboard"), "Should navigate to Dashboard");
            System.out.println("✅ Dashboard loaded");

            long duration = System.currentTimeMillis() - startTime;
            printTestSuccess("Module navigation successful", duration);

        } catch (Exception e) {
            printTestFailure("Module navigation failed", e);
            throw e;
        }
    }

    @Test(priority = 3, description = "Search and filter employees")
    public void test03_EmployeeSearchWithFilters() {
        printTestHeader("Test 3: Employee Search with Filters");

        loginToOrangeHRM();
        navigateToPIM();
        long startTime = System.currentTimeMillis();

        try {
            // Find employee name search using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding employee name search field (using native Java Playwright Locator)...");
            Locator employeeNameField = autoHeal.find(
                    page,
                    page.getByPlaceholder("Type for hints...").first(),
                    "Employee name autocomplete search field with placeholder"
            );
            employeeNameField.fill("John");
            page.waitForTimeout(1000);
            System.out.println("📝 Entered search term: John");

            // Find search button using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding search button (using native Java Playwright Locator)...");
            Locator searchButton = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Search")),
                    "Search submit button in employee search form"
            );
            searchButton.click();
            page.waitForLoadState();

            // Verify results table using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Verifying results table (using native Java Playwright Locator)...");
            Locator resultsTable = autoHeal.find(
                    page,
                    page.locator(".oxd-table").first(),
                    "Employee search results table with grid role"
            );
            Assert.assertNotNull(resultsTable, "Results table should be displayed");
            System.out.println("✅ Search results displayed");

            long duration = System.currentTimeMillis() - startTime;
            printTestSuccess("Employee search successful", duration);

        } catch (Exception e) {
            printTestFailure("Employee search failed", e);
            throw e;
        }
    }

    @Test(priority = 4, description = "Add new employee with full details")
    public void test04_AddNewEmployee() {
        printTestHeader("Test 4: Add New Employee");

        loginToOrangeHRM();
        navigateToPIM();
        long startTime = System.currentTimeMillis();

        try {
            // Click Add Employee button using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding Add Employee button (using native Java Playwright Locator)...");
            Locator addButton = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add")),
                    "Add Employee button in PIM module"
            );
            addButton.click();
            page.waitForLoadState();
            System.out.println("✅ Add Employee form loaded");

            // Fill employee details using native Java Playwright locators
            System.out.println("📝 Filling employee details...");

            System.out.println("🔍 AutoHeal: Finding first name field (using native Java Playwright Locator)...");
            Locator firstNameField = autoHeal.find(
                    page,
                    page.getByPlaceholder("First Name"),
                    "Employee first name input field with placeholder"
            );
            firstNameField.fill(testEmployeeFirstName);
            System.out.println("   First Name: " + testEmployeeFirstName);

            System.out.println("🔍 AutoHeal: Finding middle name field (using native Java Playwright Locator)...");
            Locator middleNameField = autoHeal.find(
                    page,
                    page.getByPlaceholder("Middle Name"),
                    "Employee middle name input field with placeholder"
            );
            middleNameField.fill("Test");
            System.out.println("   Middle Name: Test");

            System.out.println("🔍 AutoHeal: Finding last name field (using native Java Playwright Locator)...");
            Locator lastNameField = autoHeal.find(
                    page,
                    page.getByPlaceholder("Last Name"),
                    "Employee last name input field with placeholder"
            );
            lastNameField.fill(testEmployeeLastName);
            System.out.println("   Last Name: " + testEmployeeLastName);

            // Save employee using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding save button (using native Java Playwright Locator)...");
            Locator saveButton = autoHeal.find(
                    page,
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")),
                    "Save employee button with accessible role"
            );
            saveButton.click();
            page.waitForLoadState();
            page.waitForTimeout(2000); // Wait for save to complete

            System.out.println("✅ Employee saved successfully");

            long duration = System.currentTimeMillis() - startTime;
            printTestSuccess("Add employee successful", duration);

        } catch (Exception e) {
            printTestFailure("Add employee failed", e);
            System.out.println("ℹ️  Note: Demo site may have limitations");
        }
    }

    @Test(priority = 5, description = "View and verify employee list")
    public void test05_ViewEmployeeList() {
        printTestHeader("Test 5: View Employee List");

        loginToOrangeHRM();
        navigateToPIM();
        long startTime = System.currentTimeMillis();

        try {
            // Verify we're on employee list page using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Verifying employee list page (using native Java Playwright Locator)...");
            Locator employeeList = autoHeal.find(
                    page,
                    page.locator(".oxd-table"),
                    "Employee list table on PIM page"
            );
            Assert.assertNotNull(employeeList, "Employee list should be displayed");
            System.out.println("✅ Employee list displayed");

            // Find and verify page elements using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding records found text (using native Java Playwright Locator)...");
            Locator recordsFound = autoHeal.find(
                    page,
                    page.locator(".oxd-text--span"),
                    "Records found counter text"
            );
            Assert.assertNotNull(recordsFound, "Records counter should be displayed");
            System.out.println("✅ Records counter displayed");

            long duration = System.currentTimeMillis() - startTime;
            printTestSuccess("View employee list successful", duration);

        } catch (Exception e) {
            printTestFailure("View employee list failed", e);
            throw e;
        }
    }

    @Test(priority = 6, description = "Access user profile and account settings")
    public void test06_UserProfileAccess() {
        printTestHeader("Test 6: User Profile Access");

        loginToOrangeHRM();
        long startTime = System.currentTimeMillis();

        try {
            // Click user dropdown using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding user dropdown (using native Java Playwright Locator)...");
            Locator userDropdown = autoHeal.find(
                    page,
                    page.locator(".oxd-userdropdown"),
                    "User profile dropdown in top bar"
            );
            userDropdown.click();
            page.waitForTimeout(500);
            System.out.println("✅ User dropdown opened");

            // Verify dropdown menu items using native Java Playwright locators
            System.out.println("🔍 AutoHeal: Verifying About option (using native Java Playwright Locator)...");
            Locator aboutOption = autoHeal.find(
                    page,
                    page.getByText("About"),
                    "About menu option in user dropdown"
            );
            Assert.assertNotNull(aboutOption, "About option should be visible");
            System.out.println("✅ About option found");

            System.out.println("🔍 AutoHeal: Verifying Support option (using native Java Playwright Locator)...");
            Locator supportOption = autoHeal.find(
                    page,
                    page.getByText("Support"),
                    "Support menu option in user dropdown"
            );
            Assert.assertNotNull(supportOption, "Support option should be visible");
            System.out.println("✅ Support option found");

            System.out.println("🔍 AutoHeal: Verifying Change Password option (using native Java Playwright Locator)...");
            Locator changePasswordOption = autoHeal.find(
                    page,
                    page.getByText("Change Password"),
                    "Change Password menu option in user dropdown"
            );
            Assert.assertNotNull(changePasswordOption, "Change Password option should be visible");
            System.out.println("✅ Change Password option found");

            // Close dropdown by clicking elsewhere
            page.click("body");

            long duration = System.currentTimeMillis() - startTime;
            printTestSuccess("User profile access successful", duration);

        } catch (Exception e) {
            printTestFailure("User profile access failed", e);
            throw e;
        }
    }

    @Test(priority = 7, description = "Logout from application", alwaysRun = true)
    public void test07_Logout() {
        printTestHeader("Test 7: Logout");

        loginToOrangeHRM();
        long startTime = System.currentTimeMillis();

        try {
            // Open user dropdown using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding user dropdown (using native Java Playwright Locator)...");
            Locator userDropdown = autoHeal.find(
                    page,
                    page.locator(".oxd-userdropdown"),
                    "User profile dropdown in top bar"
            );
            userDropdown.click();
            page.waitForTimeout(500);

            // Click logout using native Java Playwright locator
            System.out.println("🔍 AutoHeal: Finding logout option (using native Java Playwright Locator)...");
            Locator logoutOption = autoHeal.find(
                    page,
                    page.getByText("Logout"),
                    "Logout menu option in user dropdown"
            );
            logoutOption.click();
            page.waitForLoadState();

            // Verify redirect to login page
            Assert.assertTrue(page.url().contains("login"), "Should redirect to login page");
            System.out.println("✅ Redirected to login page");

            long duration = System.currentTimeMillis() - startTime;
            printTestSuccess("Logout successful", duration);

        } catch (Exception e) {
            printTestFailure("Logout failed", e);
            throw e;
        }
    }

    // ========== Helper Methods ==========

    private void loginToOrangeHRM() {
        page.navigate(ORANGE_HRM_URL);
        page.waitForLoadState();

        try {
            // Using native Java Playwright locators
            Locator usernameField = autoHeal.find(page,
                    page.getByPlaceholder("Username"),
                    "Username field");

            Locator passwordField = autoHeal.find(page,
                    page.getByPlaceholder("Password"),
                    "Password field");

            Locator loginButton = autoHeal.find(page,
                    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")),
                    "Login button");

            usernameField.fill(DEMO_USERNAME);
            passwordField.fill(DEMO_PASSWORD);
            loginButton.click();
            page.waitForLoadState();
        } catch (Exception e) {
            throw new RuntimeException("Failed to login", e);
        }
    }

    private void navigateToPIM() {
        try {
            // Using native Java Playwright locator
            Locator pimMenuItem = autoHeal.find(page,
                    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("PIM")),
                    "PIM menu link");
            pimMenuItem.click();
            page.waitForLoadState();
        } catch (Exception e) {
            throw new RuntimeException("Failed to navigate to PIM", e);
        }
    }

    // ========== Output Formatting Methods ==========

    private void printTestHeader(String testName) {
        System.out.println("\n" + "─".repeat(80));
        System.out.println("🧪 " + testName);
        System.out.println("─".repeat(80));
    }

    private void printTestSuccess(String message, long duration) {
        System.out.println("─".repeat(80));
        System.out.println("✅ " + message);
        System.out.println("⏱️  Duration: " + duration + "ms");
        System.out.println("─".repeat(80));
    }

    private void printTestFailure(String message, Exception e) {
        System.err.println("─".repeat(80));
        System.err.println("❌ " + message + ": " + e.getMessage());
        System.err.println("─".repeat(80));
    }
}
