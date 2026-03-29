package com.qa.pages;

import com.qa.utils.WaitHelper;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * DashboardPage — Page Object for the post-login landing page.
 * Used to assert successful login and perform logout actions.
 *
 * Locators are based on practicetestautomation.com/logged-in-successfully/
 * Replace selectors for your actual application.
 */
public class DashboardPage extends BasePage {

    // ─── Locators ─────────────────────────────────────────────────────────────

    // Success heading shown after login
    @FindBy(css = "h1, .post-title, .entry-title")
    private WebElement pageHeading;

    // Logout link / button
    @FindBy(css = "a[href*='logout'], button.logout, #logout, a.logout")
    private WebElement logoutButton;

    // Welcome/user greeting
    @FindBy(css = ".logged-in-as, .welcome-message, #welcome, h2")
    private WebElement welcomeMessage;

    // ─── Constructor ──────────────────────────────────────────────────────────
    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Clicks the logout button / link to end the session.
     */
    public LoginPage logout() {
        try {
            WaitHelper.waitForClickability(driver, logoutButton);
            click(logoutButton);
            logger.info("Logout clicked — session ended.");
        } catch (Exception e) {
            logger.warn("Logout button not found, attempting URL-based logout.");
            // Fallback: navigate to logout URL directly
            driver.get(driver.getCurrentUrl().replaceAll("/logged-in.*", "/practice-test-login/"));
        }
        return new LoginPage(driver);
    }

    // ─── Assertions / Getters ─────────────────────────────────────────────────

    /**
     * Returns true if the dashboard / logged-in page is displayed.
     */
    public boolean isLoginSuccessful() {
        boolean onDashboard = getCurrentUrl().contains("logged-in") || getCurrentUrl().contains("dashboard");
        logger.info("Login success check — current URL: {} | result: {}", getCurrentUrl(), onDashboard);
        return onDashboard;
    }

    /**
     * Returns the heading text of the dashboard page.
     */
    public String getPageHeading() {
        try {
            WaitHelper.waitForVisibility(driver, pageHeading);
            return getText(pageHeading);
        } catch (Exception e) {
            logger.warn("Could not get page heading: {}", e.getMessage());
            return driver.getTitle();
        }
    }

    /**
     * Returns true if the logout button is visible on the page.
     */
    public boolean isLogoutButtonVisible() {
        return isVisible(logoutButton);
    }
}
