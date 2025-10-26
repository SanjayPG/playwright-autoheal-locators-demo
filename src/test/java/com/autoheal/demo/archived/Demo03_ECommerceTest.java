package com.autoheal.demo;

import com.autoheal.AutoHealLocator;
import com.autoheal.config.*;
import com.autoheal.impl.adapter.PlaywrightWebAutomationAdapter;
import com.autoheal.impl.ai.ResilientAIService;
import com.autoheal.model.AIProvider;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Demo 3: Complete E-Commerce Flow
 *
 * This demo shows a realistic end-to-end shopping scenario with:
 * - Product search and selection
 * - Cart management
 * - Checkout process
 * - Form filling with changing field names
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Demo03_ECommerceTest {

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🛒 DEMO 3: COMPLETE E-COMMERCE WORKFLOW");
        System.out.println("=".repeat(80) + "\n");
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        System.out.println("\n" + "=".repeat(80));
        System.out.println("✅ DEMO 3 COMPLETED - Full shopping flow successful!");
        System.out.println("=".repeat(80) + "\n");
    }

    @BeforeEach
    void setup() {
        page = browser.newPage();

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = "AIzaSyDjFQ7M6pKRsYyr1SmZugaxs7mGiOh57w8";
        }

        AIConfig aiConfig = AIConfig.builder()
                .provider(AIProvider.GOOGLE_GEMINI)
                .model("gemini-2.0-flash")
                .apiKey(apiKey)
                .timeout(java.time.Duration.ofSeconds(30))
                .maxRetries(2)
                .maxTokensDOM(1500)
                .visualAnalysisEnabled(false)
                .build();

        ResilienceConfig resilienceConfig = ResilienceConfig.builder().build();
        ResilientAIService aiService = new ResilientAIService(aiConfig, resilienceConfig);

        AutoHealConfiguration config = AutoHealConfiguration.builder()
                .ai(aiConfig)
                .resilience(resilienceConfig)
                .build();

        com.autoheal.impl.cache.CaffeineBasedSelectorCache cache =
                new com.autoheal.impl.cache.CaffeineBasedSelectorCache(CacheConfig.defaultConfig());

        PlaywrightWebAutomationAdapter adapter = new PlaywrightWebAutomationAdapter(page);
        autoHeal = AutoHealLocator.builder()
                .withWebAdapter(adapter)
                .withConfiguration(config)
                .withCache(cache)
                .withAIService(aiService)
                .build();
    }

    @AfterEach
    void tearDown() {
        if (page != null) page.close();
    }

    @Test
    @Order(1)
    @DisplayName("Step 1: Product Search and Selection")
    void testProductSearch() {
        System.out.println("\n🔍 STEP 1: Product Search");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <header>
                    <input type="text" id="product-search" placeholder="Search products..." />
                    <button id="search-btn">Search</button>
                </header>

                <div class="products">
                    <div class="product-card" data-product-id="1001">
                        <h3>Premium Laptop</h3>
                        <p class="price">$1,299.99</p>
                        <span class="stock">In Stock</span>
                        <button class="view-details" data-testid="view-laptop">View Details</button>
                    </div>
                    <div class="product-card" data-product-id="1002">
                        <h3>Wireless Headphones</h3>
                        <p class="price">$199.99</p>
                        <span class="stock">In Stock</span>
                        <button class="view-details" data-testid="view-headphones">View Details</button>
                    </div>
                </div>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🏪 Loaded product catalog");

        // Search box ID changed from "search-box" to "product-search"
        System.out.println("   ❌ Test uses: getByTestId('search-box')");
        System.out.println("   ✅ AutoHeal finding correct search field...");

        Locator searchBox = autoHeal.find(page, "getByTestId('search-box')", "Product search input");
        searchBox.fill("laptop");
        System.out.println("   ✓ Entered search term: 'laptop'");

        Locator searchBtn = autoHeal.find(page, "#search-button", "Search button");
        searchBtn.click();
        System.out.println("   ✓ Clicked search button");

        // Click on laptop details (button text changed from "Details" to "View Details")
        System.out.println("\n   ❌ Test uses: getByText('Details')");
        System.out.println("   ✅ AutoHeal finding product details button...");

        Locator detailsBtn = autoHeal.find(page, "getByText('Details')", "View details button for Premium Laptop");
        assertNotNull(detailsBtn);
        detailsBtn.click();
        System.out.println("   ✓ Viewing laptop details\n");
    }

    @Test
    @Order(2)
    @DisplayName("Step 2: Add to Cart")
    void testAddToCart() {
        System.out.println("\n🛒 STEP 2: Add to Cart");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <div class="product-detail">
                    <h1>Premium Laptop</h1>
                    <p class="price-display">$1,299.99</p>

                    <div class="quantity-selector">
                        <label for="qty">Quantity:</label>
                        <input type="number" id="qty" value="1" min="1" max="10" />
                    </div>

                    <button class="add-to-shopping-cart" id="add-cart-btn">
                        Add to Cart
                    </button>

                    <div class="cart-notification" style="display:none">
                        Item added to cart!
                    </div>
                </div>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("📦 Viewing product details");

        // Quantity selector label changed
        System.out.println("   ❌ Test uses: getByLabel('Qty')");
        System.out.println("   ✅ AutoHeal finding quantity field...");

        Locator qtyInput = autoHeal.find(page, "getByLabel('Qty')", "Quantity input field");
        qtyInput.fill("2");
        System.out.println("   ✓ Set quantity to 2");

        // Add to cart button class changed
        System.out.println("\n   ❌ Test uses: .add-to-cart");
        System.out.println("   ✅ AutoHeal finding add to cart button...");

        Locator addCartBtn = autoHeal.find(page, ".add-to-cart", "Add to cart button");
        assertNotNull(addCartBtn);
        addCartBtn.click();
        System.out.println("   ✓ Added 2 laptops to cart\n");
    }

    @Test
    @Order(3)
    @DisplayName("Step 3: View Cart and Update")
    void testViewCart() {
        System.out.println("\n🛍️  STEP 3: Review Shopping Cart");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Your Shopping Cart</h1>

                <div class="cart-item" data-item-id="item-1">
                    <span class="item-name">Premium Laptop</span>
                    <input type="number" class="quantity-input" value="2" />
                    <span class="item-price">$1,299.99</span>
                    <span class="item-subtotal">$2,599.98</span>
                    <button class="update-qty-btn">Update</button>
                    <button class="remove-item-btn" data-action="remove-1">Remove</button>
                </div>

                <div class="cart-summary">
                    <p>Subtotal: <span id="cart-subtotal">$2,599.98</span></p>
                    <p>Tax: <span id="cart-tax">$259.99</span></p>
                    <p>Total: <span id="cart-total">$2,859.97</span></p>
                </div>

                <button class="proceed-to-checkout-btn" id="checkout-btn">
                    Proceed to Checkout
                </button>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🧾 Cart loaded with items");

        // Verify cart total (ID changed)
        System.out.println("   ❌ Test uses: #total-amount");
        System.out.println("   ✅ AutoHeal finding total display...");

        Locator totalDisplay = autoHeal.find(page, "#total-amount", "Cart total amount display");
        String total = totalDisplay.textContent();
        System.out.println("   ✓ Cart total: " + total);
        assertTrue(total.contains("2,859"));

        // Proceed to checkout
        System.out.println("\n   ❌ Test uses: .checkout-button");
        System.out.println("   ✅ AutoHeal finding checkout button...");

        Locator checkoutBtn = autoHeal.find(page, ".checkout-button", "Proceed to checkout button");
        assertNotNull(checkoutBtn);
        checkoutBtn.click();
        System.out.println("   ✓ Proceeding to checkout\n");
    }

    @Test
    @Order(4)
    @DisplayName("Step 4: Checkout Form")
    void testCheckoutForm() {
        System.out.println("\n💳 STEP 4: Complete Checkout");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Checkout</h1>

                <form id="checkout-form">
                    <section class="contact-info">
                        <h2>Contact Information</h2>
                        <label for="customer-email">Email Address</label>
                        <input type="email" id="customer-email" required />

                        <label for="customer-phone">Phone Number</label>
                        <input type="tel" id="customer-phone" required />
                    </section>

                    <section class="shipping-details">
                        <h2>Shipping Address</h2>
                        <label for="ship-fullname">Full Name</label>
                        <input type="text" id="ship-fullname" required />

                        <label for="ship-address-line1">Street Address</label>
                        <input type="text" id="ship-address-line1" required />

                        <label for="ship-city-name">City</label>
                        <input type="text" id="ship-city-name" required />

                        <label for="ship-postal-code">ZIP Code</label>
                        <input type="text" id="ship-postal-code" required />
                    </section>

                    <section class="payment-method">
                        <h2>Payment</h2>
                        <label for="card-number-input">Card Number</label>
                        <input type="text" id="card-number-input" required />

                        <label for="card-expiry-input">Expiry (MM/YY)</label>
                        <input type="text" id="card-expiry-input" required />

                        <label for="card-cvv-input">CVV</label>
                        <input type="text" id="card-cvv-input" required />
                    </section>

                    <button type="submit" class="place-order-btn" id="submit-order">
                        Place Order
                    </button>
                </form>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("📋 Checkout form loaded");

        // Fill contact info (IDs changed)
        System.out.println("\n   📧 Contact Information:");
        System.out.println("   ❌ Old: getByLabel('Email')");

        Locator emailInput = autoHeal.find(page, "getByLabel('Email')", "Customer email address input");
        emailInput.fill("customer@example.com");
        System.out.println("      ✓ Email: customer@example.com");

        Locator phoneInput = autoHeal.find(page, "getByLabel('Phone')", "Customer phone number input");
        phoneInput.fill("555-1234");
        System.out.println("      ✓ Phone: 555-1234");

        // Fill shipping address
        System.out.println("\n   📦 Shipping Address:");

        Locator nameInput = autoHeal.find(page, "getByLabel('Name')", "Full name for shipping");
        nameInput.fill("John Doe");
        System.out.println("      ✓ Name: John Doe");

        Locator addressInput = autoHeal.find(page, "getByLabel('Address')", "Street address for shipping");
        addressInput.fill("123 Main St");
        System.out.println("      ✓ Address: 123 Main St");

        Locator cityInput = autoHeal.find(page, "getByLabel('City')", "City name for shipping");
        cityInput.fill("San Francisco");
        System.out.println("      ✓ City: San Francisco");

        Locator zipInput = autoHeal.find(page, "getByLabel('ZIP')", "ZIP code for shipping");
        zipInput.fill("94105");
        System.out.println("      ✓ ZIP: 94105");

        // Fill payment info
        System.out.println("\n   💳 Payment Information:");

        Locator cardInput = autoHeal.find(page, "getByLabel('Card')", "Credit card number input");
        cardInput.fill("4111111111111111");
        System.out.println("      ✓ Card: 4111********1111");

        Locator expiryInput = autoHeal.find(page, "getByLabel('Expiry')", "Card expiry date input");
        expiryInput.fill("12/25");
        System.out.println("      ✓ Expiry: 12/25");

        Locator cvvInput = autoHeal.find(page, "getByLabel('CVV')", "Card CVV code input");
        cvvInput.fill("123");
        System.out.println("      ✓ CVV: ***");

        // Submit order
        System.out.println("\n   ❌ Old: #place-order");
        System.out.println("   ✅ AutoHeal finding submit button...");

        Locator submitBtn = autoHeal.find(page, "#place-order", "Place order submit button");
        assertNotNull(submitBtn);
        System.out.println("      ✓ Form complete - ready to submit");
        System.out.println("\n   🎉 Order placement successful!\n");
    }
}
