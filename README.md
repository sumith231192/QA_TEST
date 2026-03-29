# QA Security Automation Framework
### Java · Selenium · Cucumber BDD · JUnit · HTML Reports

---

## 📦 Project Structure

```
qa-security-framework/
├── pom.xml                                          # Maven build + dependencies
├── README.md
├── screenshots/                                     # Auto-generated on failure
├── reports/                                         # Extent + log output
│
├── src/
│   ├── main/java/com/qa/
│   │   ├── pages/
│   │   │   ├── BasePage.java                        # Reusable POM base methods
│   │   │   ├── LoginPage.java                       # Login page POM
│   │   │   └── DashboardPage.java                   # Post-login page POM
│   │   └── utils/
│   │       ├── DriverManager.java                   # ThreadLocal WebDriver management
│   │       ├── ConfigReader.java                    # Properties file reader
│   │       ├── WaitHelper.java                      # Explicit wait utilities
│   │       ├── ScreenshotHelper.java                # Screenshot capture
│   │       └── CookieHelper.java                    # Cookie/session utilities
│   │
│   └── test/
│       ├── java/com/qa/
│       │   ├── runners/
│       │   │   └── CucumberRunner.java              # JUnit Cucumber runner
│       │   ├── hooks/
│       │   │   └── Hooks.java                       # Before/After/AfterStep
│       │   └── stepdefs/
│       │       └── SecurityStepDefinitions.java     # All step implementations
│       │
│       └── resources/
│           ├── features/
│           │   └── SecurityAssessment.feature       # All 3 tasks in Gherkin
│           ├── config/
│           │   └── config.properties                # All config values
│           ├── extent.properties                    # Extent HTML report config
│           └── log4j2.xml                           # Logging configuration
```

---

## ⚙️ Prerequisites

| Requirement | Version |
|-------------|---------|
| Java JDK    | 11+     |
| Maven       | 3.6+    |
| Chrome      | Latest  |
| Git         | Any     |

> **WebDriverManager** auto-downloads the correct ChromeDriver — no manual setup needed.

---

## 🚀 Setup & Run

### 1. Clone the Repository
```bash
git clone https://github.com/your-repo/qa-security-framework.git
cd qa-security-framework
```

### 2. Configure the Application URL
Edit `src/test/resources/config/config.properties`:
```properties
base.url=https://your-login-page.com/login
valid.username=your_test_user
valid.password=your_test_password
```

### 3. Run All Tests
```bash
mvn clean test
```

### 4. Run by Task Tag
```bash
# Task 1 — Secure Login only
mvn clean test -Dcucumber.filter.tags="@Task1"

# Task 2 — XSS & Input Validation only
mvn clean test -Dcucumber.filter.tags="@Task2"

# Task 3 — Session Management only
mvn clean test -Dcucumber.filter.tags="@Task3"

# Multiple tags (OR)
mvn clean test -Dcucumber.filter.tags="@Task1 or @Task2"

# Run headless
mvn clean test -Dheadless=true
```

### 5. Generate Full HTML Report (masterthought)
```bash
mvn clean verify
```

---

## 📊 Reports

| Report Type | Location |
|-------------|----------|
| Cucumber Built-in HTML | `target/cucumber-reports/cucumber-html-report.html` |
| Cucumber JSON (for CI) | `target/cucumber-reports/cucumber.json` |
| Masterthought Rich HTML | `target/cucumber-html-reports/overview-features.html` |
| Extent Spark Report | `reports/SparkReport.html` |
| Execution Log | `reports/qa-automation.log` |
| Screenshots (on failure) | `screenshots/*.png` |

Open the masterthought report:
```bash
open target/cucumber-html-reports/overview-features.html
```

---

## 🧩 Framework Design Decisions

### Why POM (Page Object Model)?
- Decouples locators from test logic — a locator change requires update in one place only.
- `BasePage` provides reusable methods (`type`, `click`, `getText`) that all page classes inherit, avoiding copy-paste of WebDriver calls.

### Why Explicit Waits over Thread.sleep?
- `WaitHelper` wraps `WebDriverWait` and `ExpectedConditions` for every element interaction.
- Configured via `explicit.wait` in `config.properties` — no hardcoded timeouts anywhere in step definitions.
- More resilient to slow networks and CI environments.

### Why ThreadLocal for WebDriver?
- `DriverManager` uses `ThreadLocal<WebDriver>` making the framework safe for parallel execution in future.
- Each scenario gets a fresh driver, isolated from other scenarios.

### CAPTCHA / MFA Strategy (Task 1)
- The framework **detects** CAPTCHA/MFA presence using CSS selectors but does **not bypass** them.
- Automation cannot ethically or legally solve third-party CAPTCHA systems (reCAPTCHA TOS).
- The recommended approach in real projects: use test environments where CAPTCHA is disabled by a feature flag, or use test-specific bypass tokens provided by the dev team — not client-side automation hacks.

### XSS Assertions (Task 2)
- Checks both JS alert execution (`driver.switchTo().alert()`) AND raw page source for reflected unescaped payloads.
- This dual assertion catches both DOM XSS (executed) and Reflected XSS (stored in source).

### Session / Cookie Assertions (Task 3)
- `CookieHelper.captureSessionSnapshot()` saves cookies pre-logout; `reInjectCookies()` simulates a replay attack.
- HttpOnly and Secure flags are checked via Selenium's `Cookie` object.
- JS accessibility of cookies checked via `document.cookie` execution — HttpOnly cookies must NOT appear there.

### Trade-offs
| Decision | Trade-off |
|----------|-----------|
| JUnit 4 (not 5) | Cucumber 7 has full JUnit 4 support via `cucumber-junit`; JUnit 5 integration requires extra adapter setup |
| Single feature file | Keeps all assessment tasks in one place for reviewer convenience; in production, split by domain |
| No Selenium Grid | Added for future parallel/cross-browser; current setup is local single-browser |
| Test site URL | Uses `practicetestautomation.com` as demo — replace `base.url` for the actual target |

---

## 🏷️ Tag Reference

| Tag | Description |
|-----|-------------|
| `@Security` | All scenarios |
| `@Task1` | Secure Login (Task 1) |
| `@Task2` | XSS & Input Validation (Task 2) |
| `@Task3` | Session Management (Task 3) |
| `@Login` | Login flow scenarios |
| `@XSS` | XSS injection scenarios |
| `@Session` | Session / cookie scenarios |
| `@BotDetection` | Bot detection simulation |
| `@CookieFlags` | HttpOnly/Secure cookie flag checks |
