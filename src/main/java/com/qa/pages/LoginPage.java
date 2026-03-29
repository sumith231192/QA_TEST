package com.qa.pages;

import com.qa.utils.ConfigReader;
import com.qa.utils.WaitHelper;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage — Page Object Model for the login page.
 *
 * XSS alert handling:
 *  clickLogin() automatically checks for and dismisses any JS alert that fires
 *  immediately after form submission. If an alert fires, it means the page is
 *  vulnerable to XSS — this is recorded via xssAlertFired flag for assertion.
 *  Dismissing it prevents the alert from blocking the test run and from
 *  embedding raw script output into the Cucumber HTML report.
 */
public class LoginPage extends BasePage {

    private final String PAGE_URL = ConfigReader.getBaseUrl();

    // ─── Tracks whether an XSS alert fired during this page interaction ───────
    private boolean xssAlertFired    = false;
    private String  xssAlertText     = "";

    // ─── Locators ─────────────────────────────────────────────────────────────

    @FindBy(id = "username")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "submit")
    private WebElement loginButton;

    @FindBy(xpath = "//div[@id ='error']")
    private WebElement errorMessage;

    @FindBy(css = ".g-recaptcha, [data-sitekey], iframe[src*='recaptcha']")
    private WebElement captchaFrame;

    @FindBy(css = "input[name='otp'], input[name='mfa'], input[id*='mfa'], input[id*='otp']")
    private WebElement mfaInput;

    @FindBy(css = "button[type='submit'][id*='mfa'], input[type='submit'][value*='Verify']")
    private WebElement mfaSubmitButton;

    @FindBy(css = ".bot-detection, #bot-warning, [class*='access-denied'], [class*='rate-limit']")
    private WebElement botDetectionBanner;

    // ─── Constructor ──────────────────────────────────────────────────────────

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ─── Navigation ───────────────────────────────────────────────────────────

    public LoginPage open() {
        navigateTo(PAGE_URL);
        // Reset alert state on each page open
        xssAlertFired = false;
        xssAlertText  = "";
        logger.info("Login page opened: {}", PAGE_URL);
        return this;
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        // Check immediately if typing the value triggered an alert (DOM XSS)
        handleAlertIfPresent("after enterUsername");
        logger.info("Username field populated.");
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        // Check immediately if typing the value triggered an alert (DOM XSS)
        handleAlertIfPresent("after enterPassword");
        logger.info("Password field populated.");
        return this;
    }

    /**
     * Clicks the login button and immediately handles any JS alert that fires.
     * If an XSS alert appears, it is dismissed and recorded — the test continues
     * and the assertion step will catch it via isXssAlertFired().
     */
    public LoginPage clickLogin() {
        click(loginButton);
        // Give the page a moment to execute any injected script
        WaitHelper.pause(500);
        handleAlertIfPresent("after clickLogin");
        logger.info("Login button clicked.");
        return this;
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public LoginPage enterMfaCode(String code) {
        if (isMfaChallengePresent()) {
            type(mfaInput, code);
            click(mfaSubmitButton);
            logger.info("MFA code submitted.");
        }
        return this;
    }

    // ─── XSS Alert Handling ───────────────────────────────────────────────────

    /**
     * Checks if a JS alert is currently open. If yes:
     *  1. Reads the alert text (evidence of XSS execution)
     *  2. Dismisses it so the browser is unblocked
     *  3. Sets xssAlertFired = true so the assertion step can catch it
     *
     * This prevents the alert from:
     *  - Blocking the rest of the test
     *  - Appearing as a popup in screenshots embedded in the report
     *  - Causing WebDriver to throw UnhandledAlertException on next action
     */
    private void handleAlertIfPresent(String context) {
        try {
            org.openqa.selenium.Alert alert = driver.switchTo().alert();
            xssAlertText  = alert.getText();
            xssAlertFired = true;
            alert.dismiss(); // dismiss — do NOT accept, treat as untrusted
            logger.warn("XSS ALERT DETECTED [{}] — alert text: '{}'. Alert dismissed.", context, xssAlertText);
        } catch (org.openqa.selenium.NoAlertPresentException e) {
            // No alert — expected normal behaviour
        } catch (Exception e) {
            logger.debug("Alert check [{}]: {}", context, e.getMessage());
        }
    }

    // ─── Assertions / State Getters ───────────────────────────────────────────

    /**
     * Returns true if a JS alert fired during any interaction on this page.
     * Calling this does NOT dismiss an alert — dismissal happens automatically
     * in enterUsername / enterPassword / clickLogin via handleAlertIfPresent().
     */
    public boolean isXssAlertFired() {
        return xssAlertFired;
    }

    /**
     * Returns the text of the XSS alert that fired, or empty string if none.
     * Use for logging evidence — do NOT include in assertion messages (report injection risk).
     */
    public String getXssAlertText() {
        return xssAlertText;
    }

    /**
     * Resets the XSS alert tracking state.
     * Call before a new injection test if reusing the same page instance.
     */
    public void resetXssAlertState() {
        xssAlertFired = false;
        xssAlertText  = "";
    }

    public String getErrorMessage() {
        try {
            WaitHelper.waitForVisibility(driver, errorMessage);
            String msg = errorMessage.getText();
            logger.info("Error message captured: {}", msg);
            return msg;
        } catch (Exception e) {
            logger.warn("Error message element not found: {}", e.getMessage());
            return "";
        }
    }

    public boolean isErrorMessageDisplayed() {
        return isVisible(errorMessage);
    }

    public boolean isCaptchaPresent() {
        boolean present = isPresent(
                org.openqa.selenium.By.cssSelector(".g-recaptcha, [data-sitekey], iframe[src*='recaptcha']"));
        logger.info("CAPTCHA present: {}", present);
        return present;
    }

    public boolean isMfaChallengePresent() {
        boolean present = isPresent(
                org.openqa.selenium.By.cssSelector("input[name='otp'], input[name='mfa'], input[id*='mfa'], input[id*='otp']"));
        logger.info("MFA challenge present: {}", present);
        return present;
    }

    public boolean isBotDetectionTriggered() {
        boolean triggered = isPresent(
                org.openqa.selenium.By.cssSelector(".bot-detection, #bot-warning, [class*='access-denied'], [class*='rate-limit']"));
        logger.info("Bot detection triggered: {}", triggered);
        return triggered;
    }

    public String getPageSource() {
        return driver.getPageSource();
    }

    public Object executeJavaScript(String script, Object... args) {
        return executeJs(script, args);
    }
}
