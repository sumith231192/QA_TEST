package com.qa.pages;

import com.qa.utils.WaitHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

/**
 * BasePage — parent class for all Page Object classes.
 * Provides reusable helper methods: type, click, getText, selectDropdown, scrollTo, etc.
 * All page classes extend this instead of directly calling WebDriver methods.
 */
public abstract class BasePage {

    protected WebDriver driver;
    protected final Logger logger = LogManager.getLogger(this.getClass());

    public BasePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ─── Navigation ────────────────────────────────────────────────────────────

    protected void navigateTo(String url) {
        logger.info("Navigating to: {}", url);
        driver.get(url);
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected String getPageTitle() {
        return driver.getTitle();
    }

    // ─── Element Interactions ──────────────────────────────────────────────────

    /**
     * Clears and types text into an input field.
     * Uses explicit wait before typing.
     */
    protected void type(WebElement element, String text) {
        WaitHelper.waitForVisibility(driver, element);
        element.clear();
        element.sendKeys(text);
        logger.debug("Typed '{}' into element.", text.length() > 20 ? text.substring(0, 20) + "..." : text);
    }

    /**
     * Clicks a visible and clickable element.
     */
    protected void click(WebElement element) {
        WaitHelper.waitForClickability(driver, element);
        element.click();
        logger.debug("Clicked element.");
    }

    /**
     * Returns trimmed visible text of an element.
     */
    protected String getText(WebElement element) {
        WaitHelper.waitForVisibility(driver, element);
        return element.getText().trim();
    }

    /**
     * Returns trimmed value attribute of an input element.
     */
    protected String getValue(WebElement element) {
        return element.getAttribute("value").trim();
    }

    /**
     * Checks if an element is currently visible on the page.
     */
    protected boolean isVisible(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks if an element is present in the DOM (not necessarily visible).
     */
    protected boolean isPresent(By locator) {
        try {
            return !driver.findElements(locator).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    // ─── JavaScript Helpers ────────────────────────────────────────────────────

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected Object executeJs(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    // ─── Dropdown ─────────────────────────────────────────────────────────────

    protected void selectByVisibleText(WebElement dropdown, String text) {
        new Select(dropdown).selectByVisibleText(text);
        logger.debug("Selected '{}' from dropdown.", text);
    }

    // ─── Hover / Actions ──────────────────────────────────────────────────────

    protected void hoverOver(WebElement element) {
        new Actions(driver).moveToElement(element).perform();
    }

    // ─── Alerts ───────────────────────────────────────────────────────────────

    /**
     * Accepts a JS alert dialog. Used in XSS tests to detect if alert fired.
     */
    protected boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    protected String getAlertTextAndAccept() {
        try {
            String alertText = driver.switchTo().alert().getText();
            driver.switchTo().alert().accept();
            return alertText;
        } catch (Exception e) {
            return null;
        }
    }
}
