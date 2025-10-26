# Playwright AutoHeal Locator Demo - Page Object Model

> **Professional test automation with AI-powered self-healing locators**

This project demonstrates the **AutoHeal Locator framework** integrated with **Playwright** and **TestNG** using the **Page Object Model** design pattern. It showcases how AI can automatically fix broken locators in real-time, making your tests more resilient and maintainable.

---

## 🎯 What is AutoHeal?

**AutoHeal** is an AI-powered test automation framework that automatically fixes broken locators when:
- ✅ Elements are moved or restructured in the DOM
- ✅ Element IDs, classes, or attributes change
- ✅ Multiple similar elements need disambiguation
- ✅ Test selectors become outdated or incorrect

**Key Innovation**: Tests use **intentionally WRONG selectors** that AutoHeal heals automatically using AI analysis.

---

## 🌟 Features Demonstrated

### 1. Page Object Model Architecture
- ✅ **BasePage** abstract class with reusable methods
- ✅ **Page Objects** for each application page (Login, Dashboard)
- ✅ **BaseTest** class managing Playwright lifecycle
- ✅ **Test Classes** focused on business scenarios

### 2. Self-Healing Capabilities
- ✅ **Wrong selectors healed automatically** - `input[name='username-WRONG']` → `input[name='username']`
- ✅ **Visual analysis** - AI analyzes screenshots when DOM analysis isn't enough
- ✅ **Intelligent caching** - Healed locators cached for performance
- ✅ **Context-aware healing** - Uses element descriptions for better accuracy

### 3. TestNG Integration
- ✅ **Suite-level reporting** with AutoHealSuiteListener
- ✅ **Test priorities** and execution order
- ✅ **BeforeMethod/AfterMethod** lifecycle management
- ✅ **HTML/JSON/Text reports** generated automatically

### 4. Professional Testing Practices
- ✅ **OrangeHRM demo site** - Real-world application testing
- ✅ **Playwright best practices** - Modern browser automation
- ✅ **Configurable via properties** - No hardcoded values
- ✅ **Comprehensive logging** - SLF4J integration

---

## 📁 Project Structure

```
playwright-autoheal-locators-demo/
│
├── src/main/java/com/autoheal/demo/
│   ├── pages/                          # Page Object Model
│   │   ├── BasePage.java              # Abstract base with common methods
│   │   ├── OrangeHRMLoginPage.java    # Login page (WRONG selectors!)
│   │   └── OrangeHRMDashboardPage.java # Dashboard page
│   │
│   └── utils/                          # Testing utilities
│       ├── AutoHealManager.java        # Factory for AutoHeal instances
│       ├── AutoHealSuiteConfig.java    # Suite configuration
│       ├── AutoHealSuiteListener.java  # TestNG listener
│       └── AutoHealReportAggregator.java # Report aggregation
│
├── src/test/java/com/autoheal/demo/
│   ├── tests/                          # Test classes
│   │   ├── BaseTest.java              # Base test with setup/teardown
│   │   ├── OrangeHRMLoginTest.java    # Login tests (2 tests)
│   │   └── OrangeHRMDashboardTest.java # Dashboard tests (2 tests)
│   │
│   └── archived/                       # Previous demo tests
│       └── [10+ archived demos]
│
├── src/main/resources/
│   └── autoheal.properties            # Configuration file
│
├── testng.xml                          # TestNG suite configuration
├── pom.xml                             # Maven dependencies
└── README.md                           # This file
```

---

## 📋 Prerequisites

- ☕ **Java 17** or higher
- 📦 **Maven 3.6+**
- 🔑 **Gemini API key** (or OpenAI/Anthropic)
- 🌐 **Internet connection** (for OrangeHRM demo site)

---

## ⚙️ Setup

### Step 1: Set Your AI API Key

**Option A: Gemini (Recommended - Free tier available)**
```bash
# Windows (PowerShell)
$env:GEMINI_API_KEY="your-gemini-api-key-here"

# Windows (CMD)
set GEMINI_API_KEY=your-gemini-api-key-here

# Linux/Mac
export GEMINI_API_KEY="your-gemini-api-key-here"
```

Get your Gemini API key: https://aistudio.google.com/app/apikey

**Option B: OpenAI**
```bash
export OPENAI_API_KEY="your-openai-api-key-here"
```

**Option C: Anthropic Claude**
```bash
export ANTHROPIC_API_KEY="your-anthropic-api-key-here"
```

### Step 2: Install Dependencies

```bash
cd C:\Backup\playwright-autoheal-locators-demo
mvn clean install
```

### Step 3: Install Playwright Browsers

```bash
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install"
```

---

## 🧪 Running Tests

### Run All Tests via TestNG Suite

```bash
mvn clean test
```

This will:
1. ✅ Run **4 tests** from 2 test classes
2. ✅ Generate **individual test reports** in `test-reports/`
3. ✅ Create **suite-level aggregated report**
4. ✅ Open browser in **non-headless mode** (watch AutoHeal in action!)

### Run Specific Test Class

```bash
# Login tests only (2 tests)
mvn test -Dtest=OrangeHRMLoginTest

# Dashboard tests only (2 tests)
mvn test -Dtest=OrangeHRMDashboardTest
```

### Run Specific Test Method

```bash
# Test successful login
mvn test -Dtest=OrangeHRMLoginTest#testSuccessfulLogin

# Test navigation with healing
mvn test -Dtest=OrangeHRMDashboardTest#testNavigationMenu
```

### Run via TestNG XML

```bash
mvn test -DsuiteXmlFile=testng.xml
```

---

## 📊 Test Scenarios

### Test 1: Successful Login ✅
**File**: `OrangeHRMLoginTest.java:testSuccessfulLogin`

**Scenario**: User logs in with valid credentials
**Intentionally Wrong Selectors**:
- `input[name='username-WRONG']` → AutoHeal finds `input[name='username']`
- `input[name='password-WRONG']` → AutoHeal finds `input[name='password']`
- `button[type='submit-WRONG']` → AutoHeal finds `button[type='submit']`

**Expected Result**: Test passes, AutoHeal heals all 3 selectors, user reaches dashboard

---

### Test 2: Invalid Login ❌
**File**: `OrangeHRMLoginTest.java:testInvalidLogin`

**Scenario**: User attempts login with invalid credentials
**AutoHeal Action**: Heals wrong selectors, enters invalid credentials
**Expected Result**: Error message displayed, AutoHeal verifies error element

---

### Test 3: Dashboard Elements Display 📊
**File**: `OrangeHRMDashboardTest.java:testDashboardElementsDisplayed`

**Scenario**: After login, verify dashboard elements are visible
**What's Tested**:
- Dashboard header text
- User name in header
- Dashboard widgets (Time at Work, My Actions, Quick Launch)

**Expected Result**: All dashboard elements found and verified

---

### Test 4: Navigation Menu 🧭
**File**: `OrangeHRMDashboardTest.java:testNavigationMenu`

**Scenario**: Navigate from Dashboard to Admin module
**Intentionally Wrong Selector**:
- Admin menu: `a[href='/web/index.php/admin/viewAdminModule-WRONG']`

**AutoHeal Action**: AI finds correct Admin menu link, clicks it
**Expected Result**: User navigates to Admin module, URL contains `/admin/`

---

## 🎓 How AutoHeal Works

### Healing Flow

```
1. Test uses WRONG selector
   ↓
2. Playwright locator fails (element not found)
   ↓
3. AutoHeal intercepts failure
   ↓
4. Check cache for healed selector
   ↓
5. If cache miss → AI Analysis
   - Analyzes DOM structure
   - Analyzes page screenshot
   - Uses element description as context
   ↓
6. AI returns healed selector
   ↓
7. Cache healed selector
   ↓
8. Test continues with healed selector ✅
```

### Code Example: BasePage Pattern

```java
// BasePage.java - Common page operations
protected void click(String selector, String description) {
    Locator locator = autoHeal.find(page, page.locator(selector), description);
    locator.click();
}

// OrangeHRMLoginPage.java - Using BasePage
private static final String USERNAME_FIELD = "input[name='username-WRONG']"; // WRONG!

public void login(String username, String password) {
    type(USERNAME_FIELD, username, "Username input field on login page");
    // AutoHeal heals the selector automatically!
}
```

### Why This Works

1. **Context is key**: Description "Username input field on login page" helps AI
2. **Visual analysis**: AI sees the screenshot, understands the UI
3. **DOM analysis**: AI analyzes HTML structure for best match
4. **Caching**: After first heal, subsequent runs use cached selector (fast!)

---

## 📈 Expected Console Output

```
🚀 Setting up Playwright and Browser for: OrangeHRMLoginTest
✅ Browser launched successfully

🔧 Setting up test: testSuccessfulLogin
✅ Test setup complete

🌐 Navigating to: https://opensource-demo.orangehrmlive.com/...
✅ Navigation complete

⚠️  Locator failed: input[name='username-WRONG']
🤖 AutoHeal: Analyzing page for "Username input field on login page"
🔍 AI Analysis: DOM + Screenshot
✅ Healed selector: input[name='username']
💾 Cached for future use

[Test continues with healed selectors...]

✅ TEST PASSED: Successfully logged in and verified dashboard
```

---

## 📊 Reports Generated

After running tests, check these locations:

### 1. TestNG HTML Report
```
test-output/index.html
```

### 2. AutoHeal Reports (per test)
```
test-reports/run_YYYY-MM-DD_HH-MM-SS/
├── OrangeHRMLoginTest_report.html
├── OrangeHRMLoginTest_report.json
├── OrangeHRMLoginTest_report.txt
├── OrangeHRMDashboardTest_report.html
├── OrangeHRMDashboardTest_report.json
└── OrangeHRMDashboardTest_report.txt
```

### 3. Suite Aggregated Report
```
test-reports/run_YYYY-MM-DD_HH-MM-SS/
└── suite-aggregate-report.html  # Combines all test reports
```

Each report shows:
- ✅ Number of locators healed
- ⏱️ Healing time per locator
- 📸 Screenshots (if available)
- 📊 Cache hit/miss statistics
- 🔍 Before/after selector comparison

---

## 🛠️ Configuration

### autoheal.properties

Located at: `src/main/resources/autoheal.properties`

**Key Settings**:

```properties
# AI Provider
autoheal.ai.provider=GOOGLE_GEMINI
autoheal.ai.api-key=${GEMINI_API_KEY}
autoheal.ai.visual-analysis-enabled=true

# Caching (for performance)
autoheal.cache.type=PERSISTENT_FILE
autoheal.cache.expire-after-write-hours=24

# Reporting
autoheal.reporting.enabled=true
autoheal.reporting.generate-html=true
autoheal.reporting.output-directory=test-reports
```

### testng.xml

**Suite Configuration**:
- Suite listener: `AutoHealSuiteListener`
- Parallel execution: `false` (sequential for demo)
- Verbose level: `2` (detailed output)
- Browser: `chromium` (non-headless)

---

## 🎯 Key Takeaways

### ✅ Benefits of AutoHeal

1. **Reduced Maintenance**: No manual selector updates when UI changes
2. **Faster Execution**: Cached selectors mean only first run needs AI
3. **Better Reliability**: Tests don't break from minor UI changes
4. **AI-Powered**: Leverages latest AI models for intelligent healing
5. **Cost-Effective**: Only pays for AI when cache misses (~$0.02/heal)

### ✅ When to Use AutoHeal

- ✅ Applications with frequent UI changes
- ✅ Legacy applications with poor locator strategies
- ✅ Teams with limited QA resources
- ✅ CI/CD pipelines requiring resilient tests

### ⚠️ When NOT to Use AutoHeal

- ❌ Stable applications with good locators already
- ❌ Tests that must fail when UI changes (compliance)
- ❌ Environments without internet access (AI APIs)

---

## 📚 Additional Resources

### Documentation
- **[Playwright AutoHeal Locator Guide](./Playwright_AutoHealLocator_Guide.md)** - Comprehensive usage guide
- **[Playwright Docs](https://playwright.dev/java)** - Official Playwright documentation
- **[TestNG Docs](https://testng.org)** - TestNG framework documentation

### AutoHeal Library
- GitHub: https://github.com/sanjaypg/autoheal-locator
- Maven: `com.autoheal:autoheal-locator:1.0.0`

### AI Providers
- **Gemini**: https://aistudio.google.com (Free tier: 15 RPM)
- **OpenAI**: https://platform.openai.com (GPT-4, GPT-3.5)
- **Anthropic**: https://anthropic.com (Claude 3)

---

## 🔍 Troubleshooting

### Issue: API Key Not Found
```
Error: AI API key not configured
```
**Solution**: Set environment variable `GEMINI_API_KEY` (or appropriate key)

### Issue: Playwright Browsers Not Installed
```
Error: Executable doesn't exist at /path/to/chromium
```
**Solution**: Run `mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install"`

### Issue: Tests Run Too Fast (Can't See Actions)
**Solution**: Increase `slowMo` in `BaseTest.java:46` from `500` to `1000` or higher

### Issue: Tests Fail on First Run
**Expected**: First run may be slower due to AI healing
**Solution**: Run tests again - subsequent runs use cached selectors and are much faster

---

## 🤝 Contributing

Want to add more test scenarios? Follow these steps:

1. Create a new Page Object in `src/main/java/com/autoheal/demo/pages/`
2. Extend `BasePage` and add page-specific methods
3. Create a test class in `src/test/java/com/autoheal/demo/tests/`
4. Extend `BaseTest` for Playwright lifecycle
5. Add test to `testng.xml`
6. Use **intentionally wrong selectors** to demonstrate AutoHeal!

---

## 📝 License

This demo project is provided as-is for educational and demonstration purposes.

---

## 🙏 Credits

- **AutoHeal Locator**: AI-powered self-healing framework
- **Playwright**: Modern browser automation by Microsoft
- **TestNG**: Flexible testing framework
- **OrangeHRM**: Open-source demo application for testing

---

**Happy Testing with AutoHeal! 🚀**
