# AutoHeal Migration Guide - Zero-Rewrite Integration for Existing Playwright Projects

## The Problem You're Solving

Your company has an existing Playwright test suite with hundreds or thousands of locators like:

```java
Locator loginButton = page.getByRole(AriaRole.BUTTON,
    new Page.GetByRoleOptions().setName("Login"));
Locator usernameField = page.getByPlaceholder("Username");
Locator saveBtn = page.getByText("Save");
```

You want to add **AI-powered self-healing** to prevent test failures when UI changes, but:

❌ **Don't want to rewrite** all your existing locators to JavaScript strings
❌ **Don't have time** for a massive refactoring effort
❌ **Can't risk** breaking existing working tests

## The Solution: Zero-Rewrite Migration

AutoHeal now supports **ZERO-REWRITE MIGRATION** - add self-healing to existing Playwright locators with minimal code changes!

---

## Migration Approaches Comparison

| Approach | Code Changes | AI Healing | Best For |
|----------|--------------|------------|----------|
| **1. Legacy (No AutoHeal)** | None | ❌ No | Projects not ready to migrate |
| **2. Zero-Rewrite Wrapper** | 1 line per element | ✅ Full | Quick migration, large codebases |
| **3. Simplified Wrapper** | 1 line per element | ✅ Full | Small projects, testing |
| **4. JavaScript Strings** | Rewrite locators | ✅ Full | New projects, best practices |
| **5. Hybrid** | Mix of above | ✅ Full | Large teams, phased rollout |

---

## Approach 1: Legacy (No AutoHeal) - Baseline

### Before AutoHeal

```java
@Test
public void testLogin() {
    // Plain Playwright - breaks if selectors change
    Locator username = page.getByPlaceholder("Username");
    Locator password = page.getByPlaceholder("Password");
    Locator loginBtn = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Login"));

    username.fill("admin");
    password.fill("pass123");
    loginBtn.click();

    // ❌ If placeholder changes, test fails
    // ❌ No self-healing mechanism
}
```

**Problems:**
- Test fails if "Username" becomes "User Name"
- Manual fix required for each breaking change
- No AI assistance

---

## Approach 2: Zero-Rewrite Wrapper ⭐ RECOMMENDED FOR MIGRATION

### Minimal Changes to Existing Code

```java
@BeforeMethod
public void setUp() {
    page = browser.newPage();
    // Create AutoHeal instance ONCE
    autoHeal = AutoHealManager.createMinimalAutoHeal(page);
}

@Test
public void testLogin() {
    // STEP 1: Keep existing locators (NO CHANGES)
    Locator existingUsername = page.getByPlaceholder("Username");
    Locator existingPassword = page.getByPlaceholder("Password");
    Locator existingLoginBtn = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Login"));

    // STEP 2: Wrap with AutoHeal (ONE LINE EACH)
    Locator username = AutoHealManager.findWithHealing(
        autoHeal, page, existingUsername, "Username input field");
    Locator password = AutoHealManager.findWithHealing(
        autoHeal, page, existingPassword, "Password input field");
    Locator loginBtn = AutoHealManager.findWithHealing(
        autoHeal, page, existingLoginBtn, "Login button");

    // STEP 3: Use normally (NO CHANGES)
    username.fill("admin");
    password.fill("pass123");
    loginBtn.click();

    // ✅ If selectors break, AI heals them automatically!
}
```

**Benefits:**
- ✅ **Minimal changes**: Just wrap each locator with one line
- ✅ **Full AI healing**: Works exactly like JavaScript string approach
- ✅ **Low risk**: Existing code structure unchanged
- ✅ **Easy rollback**: Remove wrapper lines if needed

**Migration Effort:**
- Add 1 setup line (`createMinimalAutoHeal`)
- Add 1 wrapper line per element
- Total: ~2-3 lines per test method

---

## Approach 3: Simplified Zero-Rewrite (One-Liner)

### Even Simpler - No AutoHeal Instance Needed

```java
@Test
public void testLogin() {
    // Combine locator creation + healing in one line
    Locator username = AutoHealManager.findWithMinimalHealing(
        page,
        page.getByPlaceholder("Username"),
        "Username field"
    );

    Locator password = AutoHealManager.findWithMinimalHealing(
        page,
        page.getByPlaceholder("Password"),
        "Password field"
    );

    Locator loginBtn = AutoHealManager.findWithMinimalHealing(
        page,
        page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Login")),
        "Login button"
    );

    username.fill("admin");
    password.fill("pass123");
    loginBtn.click();
}
```

**Benefits:**
- ✅ **Shortest code**: One line per element
- ✅ **No setup needed**: No AutoHeal instance creation
- ✅ **Perfect for testing**: Quick migration proof-of-concept

**Trade-offs:**
- ⚠️ Creates new AutoHeal instance per call (slightly less efficient)
- ⚠️ Better for small test suites

---

## Approach 4: JavaScript Strings ⭐ RECOMMENDED FOR NEW CODE

### Best Practice - Clear Intent

```java
@BeforeMethod
public void setUp() {
    page = browser.newPage();
    autoHeal = AutoHealManager.createMinimalAutoHeal(page);
}

@Test
public void testLogin() {
    // Direct JavaScript-style strings
    Locator username = autoHeal.find(page,
        "getByPlaceholder('Username')",
        "Username input field");

    Locator password = autoHeal.find(page,
        "getByPlaceholder('Password')",
        "Password input field");

    Locator loginBtn = autoHeal.find(page,
        "getByRole('button', { name: 'Login' })",
        "Login button");

    username.fill("admin");
    password.fill("pass123");
    loginBtn.click();
}
```

**Benefits:**
- ✅ **Clearest intent**: Locator strategy visible as string
- ✅ **Best performance**: Direct parsing, no reflection
- ✅ **Cross-language**: Same format works for JS/Python/Java Playwright
- ✅ **AI-optimized**: Trained on this format

**When to Use:**
- New test code
- Refactoring existing tests
- Best practices projects

---

## Approach 5: Hybrid ⭐ RECOMMENDED FOR LARGE TEAMS

### Mix Both Approaches - Gradual Migration

```java
@Test
public void testEmployeeManagement() {
    // Complex existing locator - use zero-rewrite
    Locator existingSearchField = page.locator("div.oxd-table")
        .locator("input[placeholder='Type for hints...']")
        .first();
    Locator searchField = AutoHealManager.findWithHealing(
        autoHeal, page, existingSearchField, "Employee search field");

    // New simple locator - use JavaScript string (best practice)
    Locator addButton = autoHeal.find(page,
        "getByRole('button', { name: 'Add' })",
        "Add Employee button");

    // Existing role-based locator - use zero-rewrite
    Locator saveBtn = AutoHealManager.findWithHealing(
        autoHeal, page,
        page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Save")),
        "Save button");

    searchField.fill("John");
    addButton.click();
    saveBtn.click();
}
```

**Strategy:**
1. **Keep complex existing locators** → Wrap with zero-rewrite
2. **Write new simple locators** → Use JavaScript strings
3. **Gradually refactor** → Move to JavaScript strings during updates

**Benefits:**
- ✅ **Flexible**: Choose best approach per situation
- ✅ **Low friction**: Teams can adopt at their own pace
- ✅ **Risk management**: Test new approach while keeping old code

---

## Step-by-Step Migration Plan

### Phase 1: Setup (5 minutes)

1. **Add AutoHeal dependency** (already in your project)
2. **Set environment variable**:
   ```bash
   # Windows CMD
   set GEMINI_API_KEY=your-key-here

   # Windows PowerShell
   $env:GEMINI_API_KEY="your-key-here"

   # Mac/Linux
   export GEMINI_API_KEY=your-key-here
   ```

3. **Import utilities**:
   ```java
   import com.autoheal.AutoHealLocator;
   import com.autoheal.demo.utils.AutoHealManager;
   ```

### Phase 2: Pilot Test (1 hour)

1. **Choose 1-2 critical tests** that break often
2. **Apply zero-rewrite approach** (Approach 2)
3. **Test with real UI changes** (change placeholders, button text)
4. **Verify AI healing works** (check logs/reports)

Example pilot test:
```java
// Before
@Test
public void testLogin() {
    page.getByPlaceholder("Username").fill("admin");
    page.getByPlaceholder("Password").fill("pass123");
    page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Login")).click();
}

// After (with AutoHeal)
@BeforeMethod
public void setUp() {
    page = browser.newPage();
    autoHeal = AutoHealManager.createMinimalAutoHeal(page);
}

@Test
public void testLogin() {
    Locator username = AutoHealManager.findWithHealing(
        autoHeal, page,
        page.getByPlaceholder("Username"),
        "Username field");

    Locator password = AutoHealManager.findWithHealing(
        autoHeal, page,
        page.getByPlaceholder("Password"),
        "Password field");

    Locator loginBtn = AutoHealManager.findWithHealing(
        autoHeal, page,
        page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Login")),
        "Login button");

    username.fill("admin");
    password.fill("pass123");
    loginBtn.click();
}
```

### Phase 3: Gradual Rollout (Weeks/Months)

**Week 1-2: Critical Tests (10-20 tests)**
- Login/Logout flows
- Payment/Checkout flows
- User registration
- Apply: Zero-Rewrite Wrapper

**Week 3-4: High-Priority Modules (50-100 tests)**
- Admin panels
- Dashboard interactions
- Form submissions
- Apply: Zero-Rewrite Wrapper or Hybrid

**Month 2+: Full Migration**
- Remaining test suites
- New tests use JavaScript strings
- Refactor old tests during updates
- Apply: Hybrid approach

### Phase 4: Optimization (Ongoing)

1. **Monitor healing reports**:
   ```bash
   # Check reports in: target/autoheal-reports/
   # Look for: Playwright_OrangeHRM_AutoHeal_Report_*.html
   ```

2. **Refine descriptions**: Improve semantic descriptions for better healing

3. **Gradually convert to JavaScript strings**: During test updates

---

## Code Examples for Common Scenarios

### Scenario 1: Page Object Model

```java
public class LoginPage {
    private final Page page;
    private final AutoHealLocator autoHeal;

    public LoginPage(Page page, AutoHealLocator autoHeal) {
        this.page = page;
        this.autoHeal = autoHeal;
    }

    // Zero-Rewrite Migration
    public Locator getUsernameField() {
        return AutoHealManager.findWithHealing(
            autoHeal, page,
            page.getByPlaceholder("Username"),
            "Username input field on login page"
        );
    }

    // Or JavaScript Strings (Recommended)
    public Locator getPasswordField() {
        return autoHeal.find(page,
            "getByPlaceholder('Password')",
            "Password input field on login page"
        );
    }

    public void login(String username, String password) {
        getUsernameField().fill(username);
        getPasswordField().fill(password);
        autoHeal.find(page,
            "getByRole('button', { name: 'Login' })",
            "Login submit button").click();
    }
}
```

### Scenario 2: Complex Chained Locators

```java
// Existing complex locator
Locator existingRow = page.locator("div.oxd-table")
    .locator("div.oxd-table-row")
    .filter(new Locator.FilterOptions().setHasText("John Doe"))
    .first();

// Wrap with AutoHeal
Locator healedRow = AutoHealManager.findWithHealing(
    autoHeal, page, existingRow,
    "Table row containing employee John Doe"
);

healedRow.click();
```

### Scenario 3: Data-Driven Tests

```java
@DataProvider(name = "loginData")
public Object[][] getLoginData() {
    return new Object[][] {
        {"Admin", "admin123", true},
        {"InvalidUser", "wrong", false}
    };
}

@Test(dataProvider = "loginData")
public void testLoginWithData(String username, String password, boolean shouldSucceed) {
    // Use simplified wrapper for data-driven tests
    Locator usernameField = AutoHealManager.findWithMinimalHealing(
        page, page.getByPlaceholder("Username"), "Username field");

    Locator passwordField = AutoHealManager.findWithMinimalHealing(
        page, page.getByPlaceholder("Password"), "Password field");

    Locator loginBtn = AutoHealManager.findWithMinimalHealing(
        page, page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Login")),
        "Login button");

    usernameField.fill(username);
    passwordField.fill(password);
    loginBtn.click();

    // Assertions...
}
```

---

## Troubleshooting

### Issue 1: "Cannot extract locator string from Playwright Locator"

**Cause**: Some complex Playwright Locators cannot be introspected via reflection.

**Solution**: Use JavaScript strings directly:

```java
// Instead of this:
Locator complex = AutoHealManager.findWithHealing(
    autoHeal, page,
    page.locator("complex-selector").filter(...).nth(2),  // ❌ Too complex
    "Description"
);

// Use this:
Locator complex = autoHeal.find(page,
    "locator('complex-selector').filter(...).nth(2)",  // ✅ JavaScript string
    "Description"
);
```

### Issue 2: AutoHeal instance per call is slow

**Cause**: Using `findWithMinimalHealing()` creates new instance each time.

**Solution**: Create instance once in `@BeforeMethod`:

```java
@BeforeMethod
public void setUp() {
    page = browser.newPage();
    autoHeal = AutoHealManager.createMinimalAutoHeal(page);  // Create once
}

@Test
public void test() {
    // Use the shared instance
    Locator elem = AutoHealManager.findWithHealing(
        autoHeal, page, page.getByText("..."), "..."
    );
}
```

### Issue 3: API key not found

**Error**: `AutoHeal AI configuration error: API key is required`

**Solution**: Set environment variable before running tests:

```bash
# Verify it's set:
echo %GEMINI_API_KEY%  # Windows CMD
echo $env:GEMINI_API_KEY  # PowerShell
echo $GEMINI_API_KEY  # Mac/Linux
```

---

## Testing the Migration

### Run the Migration Demo

```bash
# Run all 7 migration tests
mvn clean test -Dtest=OrangeHRMMigrationDemo

# Run specific approach test
mvn clean test -Dtest=OrangeHRMMigrationDemo#test02_ZeroRewriteMigration
```

### Check Extraction Capabilities

```java
@Test
public void checkMyLocators() {
    Locator myLocator = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Submit"));

    // Can this locator be extracted?
    if (AutoHealManager.canExtractLocatorString(myLocator)) {
        System.out.println("✅ Can use zero-rewrite migration!");
        String extracted = AutoHealManager.getLocatorString(myLocator);
        System.out.println("Extracted: " + extracted);
    } else {
        System.out.println("❌ Use JavaScript strings instead");
    }
}
```

---

## Quick Reference

### AutoHealManager Methods

| Method | Purpose | Use Case |
|--------|---------|----------|
| `createMinimalAutoHeal(page)` | Create AutoHeal with defaults | Most common setup |
| `createFullAutoHeal(page)` | Create from properties file | Advanced configuration |
| `findWithHealing(autoHeal, page, locator, desc)` | Wrap existing locator | Zero-rewrite migration |
| `findWithMinimalHealing(page, locator, desc)` | One-liner with healing | Quick testing |
| `canExtractLocatorString(locator)` | Check extraction support | Migration testing |
| `getLocatorString(locator)` | Extract locator string | Debugging |

### Locator String Formats

| Java Playwright | JavaScript String |
|-----------------|-------------------|
| `page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"))` | `"getByRole('button', { name: 'Login' })"` |
| `page.getByPlaceholder("Username")` | `"getByPlaceholder('Username')"` |
| `page.getByText("Submit")` | `"getByText('Submit')"` |
| `page.getByLabel("Email")` | `"getByLabel('Email')"` |
| `page.getByTestId("submit-btn")` | `"getByTestId('submit-btn')"` |
| `page.locator(".class")` | `".class"` |
| `page.locator("xpath=//button")` | `"xpath=//button"` |

---

## Next Steps

1. **Run the demo**: `mvn test -Dtest=OrangeHRMMigrationDemo`
2. **Try zero-rewrite** on 1-2 of your tests
3. **Monitor reports**: Check `target/autoheal-reports/`
4. **Expand gradually**: Add more tests over time
5. **Adopt best practices**: Use JavaScript strings for new code

---

## Need Help?

- **Documentation**: See `JAVA_PLAYWRIGHT_LOCATORS_GUIDE.md`
- **Examples**: Check `OrangeHRMMigrationDemo.java`
- **Minimal Setup**: See `OrangeHRMMinimalDemo.java`
- **Full Setup**: See `OrangeHRMEnhancedDemo.java`

---

## Summary

✅ **Zero-Rewrite Migration is NOW POSSIBLE** with AutoHeal!

Choose your approach:
- **Quick integration** → Zero-Rewrite Wrapper (Approach 2)
- **New projects** → JavaScript Strings (Approach 4)
- **Large teams** → Hybrid (Approach 5)

**Bottom line**: You can now add AI-powered self-healing to existing Playwright projects WITHOUT rewriting all your locators!
