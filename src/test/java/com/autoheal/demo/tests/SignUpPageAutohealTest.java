package com.autoheal.demo.tests;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Test class for Sign Up Page with Shadow DOM and Duplicate Elements
 * Demonstrates AutoHeal self-healing with INTENTIONALLY WRONG SELECTORS
 * <p>
 * All locators use WRONG values to demonstrate AutoHeal's ability to:
 * - Fix wrong class names, attributes, tags, test-ids
 * - Handle Shadow DOM elements with wrong selectors
 * - Distinguish between duplicate Submit buttons
 * - Distinguish between duplicate "Add to cart" buttons
 * <p>
 * AutoHeal will automatically detect failures and heal all selectors!
 */
public class SignUpPageAutohealTest extends BaseTest {
    private static final Logger logger = LoggerFactory.getLogger(SignUpPageAutohealTest.class);

    private static final String TEST_PAGE_URL = "file:///C:/Users/debsa/OneDrive/Desktop/HtmlTest/Test11.html";

    @BeforeMethod
    public void navigateToTestPage() {
        logger.info("🌐 Navigating to test page: {}", TEST_PAGE_URL);
        page.navigate(TEST_PAGE_URL);
        page.waitForLoadState();
        logger.info("✅ Test page loaded - ALL SELECTORS BELOW ARE INTENTIONALLY WRONG!");
    }

    /**
     * Test 1: Verify welcome message
     * WRONG SELECTOR: ".welcome-WRONG" (should be ".welcome")
     */
    @Test(priority = 1, description = "Welcome message with WRONG class name")
    public void testWelcomeMessage() {
        logger.info("=".repeat(80));
        logger.info("TEST 1: Welcome Message - WRONG selector: .welcome-WRONG");
        logger.info("=".repeat(80));

        // Using WRONG class name - AutoHeal will fix it
        Locator welcomeMsg = autoHeal.find(
                page,
                page.getByText("Welcome, WRONG"),  // WRONG! Should be ".welcome"
                "Welcome message on sign up page"
        );

        String text = welcomeMsg.textContent();
        logger.info("Welcome text: {}", text);
        Assert.assertEquals(text, "Welcome, John");

        logger.info("✅ AutoHeal fixed wrong selector!");
        logger.info("=".repeat(80));
    }

    /**
     *
     * Test 2: Verify Playwright logo
     * WRONG SELECTOR AriaRole.BUTTON (should be "AriaRole.IMG")
     */
    @Test(priority = 2, description = "Logo with WRONG alt text")
    public void testPlaywrightLogo() {
        logger.info("=".repeat(80));
        logger.info("TEST 2: Playwright Logo - WRONG alt: 'logo-WRONG'");
        logger.info("=".repeat(80));

        // Using WRONG alt text - AutoHeal will fix it
        Locator logo = autoHeal.find(
                page,
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Playwright logo")),  // WRONG! Should be IMG not button "playwright logo"
                "Playwright logo image"
        );

        Assert.assertTrue(logo.isVisible());
        String width = logo.getAttribute("width");
        logger.info("Logo width: {}", width);
        Assert.assertEquals(width, "100");

        logger.info("✅ AutoHeal fixed wrong alt text!");
        logger.info("=".repeat(80));
    }

    /**
     * Test 3: Verify issues count
     * WRONG SELECTOR: title='Count-WRONG' (should be "Issues count")
     */
    @Test(priority = 3, description = "Issues count with WRONG title")
    public void testIssuesCount() {
        logger.info("=".repeat(80));
        logger.info("TEST 3: Issues Count - WRONG title: 'Count-WRONG'");
        logger.info("=".repeat(80));

        // Using WRONG title attribute - AutoHeal will fix it
        Locator issues = autoHeal.find(
                page,
                page.getByTitle("Issues-WRONG"),  // WRONG! Should be "Issues count"
                "Issues count display"
        );

        String text = issues.textContent();
        logger.info("Issues text: {}", text);
        Assert.assertEquals(text, "25 issues");

        logger.info("✅ AutoHeal fixed wrong title!");
        logger.info("=".repeat(80));
    }

    /**
     * Test 4: Verify heading
     * WRONG SELECTOR: h2 (should be h1)
     */
    @Test(priority = 4, description = "Heading with WRONG tag")
    public void testHeading() {
        logger.info("=".repeat(80));
        logger.info("TEST 4: Sign Up Heading - WRONG tag: h2 (should be h1)");
        logger.info("=".repeat(80));

        // Using WRONG tag - AutoHeal will fix it
        Locator heading = autoHeal.find(
                page,
                page.locator("h2"),  // WRONG! Should be "h1"
                "Sign up heading"
        );

        String text = heading.textContent();
        logger.info("Heading text: {}", text);
        Assert.assertEquals(text, "Sign up");

        logger.info("✅ AutoHeal fixed wrong tag!");
        logger.info("=".repeat(80));
    }

    /**
     * Test 5: Subscribe checkbox interaction
     * WRONG SELECTOR: name='subscription-WRONG' (should be "subscribe")
     */
    @Test(priority = 5, description = "Checkbox with WRONG name")
    public void testSubscribeCheckbox() {
        logger.info("=".repeat(80));
        logger.info("TEST 5: Subscribe Checkbox - WRONG name: 'subscription-WRONG'");
        logger.info("=".repeat(80));

        // Using WRONG name attribute - AutoHeal will fix it
        Locator checkbox = autoHeal.find(
                page,
                "input[type='checkbox'][name='subscription-WRONG']",  // WRONG! Should be "subscribe"
                "Subscribe checkbox"
        );

        Assert.assertFalse(checkbox.isChecked());

        logger.info("Step 1: Checking checkbox");
        checkbox.check();
        Assert.assertTrue(checkbox.isChecked());

        logger.info("Step 2: Unchecking checkbox");
        checkbox.uncheck();
        Assert.assertFalse(checkbox.isChecked());

        logger.info("✅ AutoHeal fixed wrong name attribute!");
        logger.info("=".repeat(80));
    }

    /**
     * Test 6: First submit button (duplicate buttons)
     * WRONG SELECTOR: type='button' (should be type='submit')
     */
    @Test(priority = 6, description = "First submit button with WRONG type")
    public void testFirstSubmitButton() {
        logger.info("=".repeat(80));
        logger.info("TEST 6: First Submit Button - WRONG type: 'button'");
        logger.info("=".repeat(80));

        // Using WRONG type - AutoHeal will fix it
        Locator firstButton = autoHeal.find(
                page,
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).first(),  // WRONG! Should be type='submit'
                "First submit button in form"
        );

        String text = firstButton.textContent();
        logger.info("First button text: {}", text);
        Assert.assertEquals(text.trim(), "Submit");

        logger.info("✅ AutoHeal fixed wrong type for first button!");
        logger.info("=".repeat(80));
    }

    /**
     * Test 7: Second submit button (duplicate buttons)
     * WRONG SELECTOR: //Ambiguous selector, should return second element
     */
    @Test(priority = 7, description = "Second submit button with WRONG type")
    public void testSecondSubmitButton() throws InterruptedException {
        logger.info("=".repeat(80));
        logger.info("TEST 7: Second Submit Button - WRONG type: 'button'");
        logger.info("=".repeat(80));

        // Using WRONG type - AutoHeal will fix it
        Locator secondButton = autoHeal.find(
                page,
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")), //Ambiguous selector, should click on the second element
                "Second submit button in form"
        );

        secondButton.click();
        Thread.sleep(5000);
        logger.info("Second button is clicked");

        logger.info("✅ AutoHeal fixed wrong type for second button!");
        logger.info("=".repeat(80));
    }

    /**
     * Test 8: Directions button with test-id
     * WRONG SELECTOR: data-testid='direction-WRONG' (should be "directions")
     */
    @Test(priority = 8, description = "Test-id button with WRONG id")
    public void testDirectionsButton() {
        logger.info("=".repeat(80));
        logger.info("TEST 8: Directions Button - WRONG test-id: 'direction-WRONG'");
        logger.info("=".repeat(80));

        // Using WRONG test-id - AutoHeal will fix it
        Locator directionsBtn = autoHeal.find(
                page,
                page.locator("button[data-testid='directions-WRONG']"),  // WRONG! Should be "directions"
                "Directions button with test-id and French text"
        );

        String text = directionsBtn.textContent();
        logger.info("Button text: {}", text);
        Assert.assertEquals(text, "Itinéraire");

        logger.info("Step 1: Clicking button");
        directionsBtn.click();

        logger.info("✅ AutoHeal fixed wrong test-id!");
        logger.info("=".repeat(80));
    }

    /**
     * Test 9: Shadow DOM element
     * WRONG SELECTOR: role='link' (should be role='button')
     */
    @Test(priority = 9, description = "Shadow DOM with WRONG role")
    public void testShadowDOMElement() {
        logger.info("=".repeat(80));
        logger.info("TEST 9: Shadow DOM - WRONG role: 'link' (should be 'button')");
        logger.info("=".repeat(80));

        // Using WRONG role - AutoHeal will fix it
        Locator shadowHost = autoHeal.find(
                page,
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("un--Details")), //Name should be "Details"
                "Shadow DOM host Button named Details"
        );

        Assert.assertTrue(shadowHost.isVisible());


        logger.info("✅ AutoHeal fixed wrong role!");
        logger.info("=".repeat(80));
    }


    /**
     * Test 12: Product 1 Add to cart button (duplicate buttons)
     * WRONG SELECTOR: Uses 'Item 1' instead of 'Product 1'
     */
    @Test(priority = 12, description = "Product 1 with WRONG filter text")
    public void testProduct1AddToCart() {
        logger.info("=".repeat(80));
        logger.info("TEST 12: Product 1 - WRONG filter: 'Item 1' (should be 'Product 1')");
        logger.info("=".repeat(80));

        // Using WRONG filter text - AutoHeal will fix it
        // Note: We need to use CSS that would fail first
        Locator product1Button = autoHeal.find(
                page,
                page.getByRole(AriaRole.LISTITEM).filter(new Locator.FilterOptions().setHasText("item 1 Add to cart")).getByRole(AriaRole.BUTTON),     // WRONG! Should be 'Product 1'
                "'Add to cart button' for product 1 in the list"
        );

        String text = product1Button.textContent();
        logger.info("Product 1 button text: {}", text);
        Assert.assertEquals(text.trim(), "Add to cart");

        logger.info("Step 1: Clicking Product 1 button");
        product1Button.click();

        logger.info("✅ AutoHeal fixed wrong filter text!");
        logger.info("=".repeat(80));
    }

}
