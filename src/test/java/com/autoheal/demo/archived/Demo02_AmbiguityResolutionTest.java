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
 * Demo 2: Ambiguity Resolution
 *
 * This demo shows how AutoHeal uses AI to disambiguate when multiple elements match:
 * - Multiple buttons with same text
 * - Similar inputs in different sections
 * - Repeated patterns in lists/tables
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Demo02_AmbiguityResolutionTest {

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private AutoHealLocator autoHeal;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🎯 DEMO 2: AI-POWERED AMBIGUITY RESOLUTION");
        System.out.println("=".repeat(80) + "\n");
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        System.out.println("\n" + "=".repeat(80));
        System.out.println("✅ DEMO 2 COMPLETED - AI successfully resolved all ambiguities!");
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
    @DisplayName("Ambiguity 1: Multiple 'Add to Cart' Buttons")
    void testMultipleAddToCartButtons() {
        System.out.println("\n📝 Ambiguity 1: Product Page with Multiple Items");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Products</h1>
                <div class="product" data-product="laptop">
                    <h3>Gaming Laptop</h3>
                    <p>Price: $1299</p>
                    <button class="add-cart" data-testid="add-laptop">Add to Cart</button>
                </div>
                <div class="product" data-product="phone">
                    <h3>Smartphone</h3>
                    <p>Price: $799</p>
                    <button class="add-cart" data-testid="add-phone">Add to Cart</button>
                </div>
                <div class="product" data-product="headphones">
                    <h3>Wireless Headphones</h3>
                    <p>Price: $199</p>
                    <button class="add-cart" data-testid="add-headphones">Add to Cart</button>
                </div>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🛍️  Page has 3 products, each with 'Add to Cart' button");
        System.out.println("🎯 Need: Add to Cart button for Smartphone");
        System.out.println("❌ Selector: getByText('Add') - TOO AMBIGUOUS (matches all 3)");
        System.out.println("🤖 AI analyzing context...\n");

        long startTime = System.currentTimeMillis();

        Locator phoneCart = autoHeal.find(
                page,
                "getByText('Add')",  // Ambiguous - matches all 3
                "Add to cart button for Smartphone product"  // AI uses this context
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(phoneCart);
        String testId = phoneCart.getAttribute("data-testid");

        System.out.println("✅ AI DISAMBIGUATED SUCCESSFULLY!");
        System.out.println("   Found: " + testId);
        System.out.println("   Correct button identified using product context");
        System.out.println("   Time: " + duration + "ms\n");

        assertEquals("add-phone", testId);
        phoneCart.click();
        System.out.println("   ✓ Clicked Smartphone's Add to Cart button\n");
    }

    @Test
    @Order(2)
    @DisplayName("Ambiguity 2: Shipping vs Billing Address")
    void testShippingVsBilling() {
        System.out.println("\n📝 Ambiguity 2: Dual Address Forms");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Checkout</h1>

                <section class="shipping">
                    <h2>Shipping Address</h2>
                    <input type="text" placeholder="Street" id="ship-street" />
                    <input type="text" placeholder="City" id="ship-city" />
                    <input type="text" placeholder="ZIP" id="ship-zip" />
                </section>

                <section class="billing">
                    <h2>Billing Address</h2>
                    <input type="text" placeholder="Street" id="bill-street" />
                    <input type="text" placeholder="City" id="bill-city" />
                    <input type="text" placeholder="ZIP" id="bill-zip" />
                </section>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("📦 Page has shipping AND billing forms");
        System.out.println("🎯 Need: City field in BILLING section");
        System.out.println("❌ Selector: getByPlaceholder('City') - AMBIGUOUS (2 matches)");
        System.out.println("🤖 AI analyzing section context...\n");

        long startTime = System.currentTimeMillis();

        Locator billingCity = autoHeal.find(
                page,
                "getByPlaceholder('City')",
                "City field in the billing address section"
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(billingCity);
        String fieldId = billingCity.getAttribute("id");

        System.out.println("✅ AI SELECTED CORRECT FIELD!");
        System.out.println("   Found: " + fieldId + " (billing, not shipping)");
        System.out.println("   Time: " + duration + "ms\n");

        assertEquals("bill-city", fieldId);
        billingCity.fill("New York");
        System.out.println("   ✓ Filled billing city: New York\n");
    }

    @Test
    @Order(3)
    @DisplayName("Ambiguity 3: User Table with Edit Buttons")
    void testUserTableEditButtons() {
        System.out.println("\n📝 Ambiguity 3: User Management Table");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <table>
                    <thead>
                        <tr><th>Name</th><th>Email</th><th>Actions</th></tr>
                    </thead>
                    <tbody>
                        <tr data-user="alice">
                            <td>Alice Johnson</td>
                            <td>alice@example.com</td>
                            <td><button class="edit">Edit</button></td>
                        </tr>
                        <tr data-user="bob">
                            <td>Bob Smith</td>
                            <td>bob@example.com</td>
                            <td><button class="edit">Edit</button></td>
                        </tr>
                        <tr data-user="charlie">
                            <td>Charlie Brown</td>
                            <td>charlie@example.com</td>
                            <td><button class="edit">Edit</button></td>
                        </tr>
                    </tbody>
                </table>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("👥 Table with 3 users, each has 'Edit' button");
        System.out.println("🎯 Need: Edit button for Bob Smith");
        System.out.println("❌ Selector: getByRole(button, {name: 'Edit'}) - 3 MATCHES");
        System.out.println("🤖 AI analyzing user context...\n");

        long startTime = System.currentTimeMillis();

        Locator bobEdit = autoHeal.find(
                page,
                "getByRole(button, {name: 'Edit'})",
                "Edit button for user Bob Smith in the table"
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(bobEdit);

        // Verify it's Bob's row
        Locator row = bobEdit.locator("xpath=ancestor::tr");
        String userAttr = row.getAttribute("data-user");

        System.out.println("✅ AI FOUND CORRECT USER'S BUTTON!");
        System.out.println("   User: " + userAttr);
        System.out.println("   Time: " + duration + "ms\n");

        assertEquals("bob", userAttr);
        bobEdit.click();
        System.out.println("   ✓ Clicked Bob's Edit button\n");
    }

    @Test
    @Order(4)
    @DisplayName("Ambiguity 4: Navigation Menu Links")
    void testNavigationMenu() {
        System.out.println("\n📝 Ambiguity 4: Multi-Level Navigation");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <nav class="main-nav">
                    <a href="/home">Home</a>
                    <div class="dropdown">
                        <a href="/products">Products</a>
                        <div class="submenu">
                            <a href="/products/laptops" id="nav-laptops">Laptops</a>
                            <a href="/products/phones" id="nav-phones">Phones</a>
                            <a href="/products/tablets" id="nav-tablets">Tablets</a>
                        </div>
                    </div>
                    <a href="/about">About</a>
                </nav>

                <footer>
                    <a href="/all-products" id="footer-products">Products</a>
                    <a href="/contact">Contact</a>
                </footer>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🧭 Navigation: Main menu + submenu + footer");
        System.out.println("🎯 Need: 'Phones' link in Products submenu");
        System.out.println("❌ Selector: getByText('Products') - 2 MATCHES (main + footer)");
        System.out.println("🤖 AI understanding menu structure...\n");

        long startTime = System.currentTimeMillis();

        Locator phonesLink = autoHeal.find(
                page,
                "getByText('Products')",
                "Phones link in the Products submenu of main navigation"
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(phonesLink);
        String linkId = phonesLink.getAttribute("id");

        System.out.println("✅ AI NAVIGATED MENU CORRECTLY!");
        System.out.println("   Found: " + linkId);
        System.out.println("   Time: " + duration + "ms\n");

        assertEquals("nav-phones", linkId);
        System.out.println("   ✓ Correct submenu link identified\n");
    }

    @Test
    @Order(5)
    @DisplayName("Ambiguity 5: Dynamic Shopping Cart")
    void testDynamicShoppingCart() {
        System.out.println("\n📝 Ambiguity 5: Shopping Cart with Multiple Items");
        System.out.println("-".repeat(60));

        String html = """
            <!DOCTYPE html>
            <html>
            <body>
                <h1>Your Cart</h1>
                <div class="cart-item" data-id="101">
                    <span>Wireless Mouse</span>
                    <span>Qty: 2</span>
                    <span>$29.99</span>
                    <button class="remove" data-remove="101">Remove</button>
                </div>
                <div class="cart-item" data-id="102">
                    <span>USB Keyboard</span>
                    <span>Qty: 1</span>
                    <span>$49.99</span>
                    <button class="remove" data-remove="102">Remove</button>
                </div>
                <div class="cart-item" data-id="103">
                    <span>HDMI Cable</span>
                    <span>Qty: 3</span>
                    <span>$12.99</span>
                    <button class="remove" data-remove="103">Remove</button>
                </div>
            </body>
            </html>
            """;

        page.setContent(html);
        System.out.println("🛒 Cart with 3 items, each has 'Remove' button");
        System.out.println("🎯 Need: Remove button for USB Keyboard");
        System.out.println("❌ Selector: getByText('Remove') - 3 MATCHES");
        System.out.println("🤖 AI finding correct item...\n");

        long startTime = System.currentTimeMillis();

        Locator keyboardRemove = autoHeal.find(
                page,
                "getByText('Remove')",
                "Remove button for USB Keyboard with quantity 1"
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotNull(keyboardRemove);
        String removeId = keyboardRemove.getAttribute("data-remove");

        System.out.println("✅ AI IDENTIFIED CORRECT ITEM!");
        System.out.println("   Found: product " + removeId + " (USB Keyboard)");
        System.out.println("   Time: " + duration + "ms\n");

        assertEquals("102", removeId);
        keyboardRemove.click();
        System.out.println("   ✓ Removed USB Keyboard from cart\n");
    }
}
