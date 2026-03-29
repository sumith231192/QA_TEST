package com.qa.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitHelper — centralises all explicit wait operations.
 * Reads timeout from config to avoid hard-coded wait values in tests.
 */
public class WaitHelper {

    private static final Logger logger = LogManager.getLogger(WaitHelper.class);
    private static final int DEFAULT_TIMEOUT = Integer.parseInt(ConfigReader.get("explicit.wait", "20"));

    private WaitHelper() {}

    private static WebDriverWait getWait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    public static WebElement waitForVisibility(WebDriver driver, WebElement element) {
        logger.debug("Waiting for element visibility: {}", element);
        return getWait(driver, DEFAULT_TIMEOUT).until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        logger.debug("Waiting for element visibility by locator: {}", locator);
        return getWait(driver, DEFAULT_TIMEOUT).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickability(WebDriver driver, WebElement element) {
        logger.debug("Waiting for element to be clickable: {}", element);
        return getWait(driver, DEFAULT_TIMEOUT).until(ExpectedConditions.elementToBeClickable(element));
    }

    public static WebElement waitForClickability(WebDriver driver, By locator) {
        return getWait(driver, DEFAULT_TIMEOUT).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean waitForUrlContains(WebDriver driver, String partialUrl) {
        logger.debug("Waiting for URL to contain: {}", partialUrl);
        return getWait(driver, DEFAULT_TIMEOUT).until(ExpectedConditions.urlContains(partialUrl));
    }

    public static boolean waitForUrlContains(WebDriver driver, String partialUrl, int timeoutSeconds) {
        return getWait(driver, timeoutSeconds).until(ExpectedConditions.urlContains(partialUrl));
    }

    public static WebElement waitForPresence(WebDriver driver, By locator) {
        logger.debug("Waiting for element presence: {}", locator);
        return getWait(driver, DEFAULT_TIMEOUT).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static boolean waitForInvisibility(WebDriver driver, By locator) {
        logger.debug("Waiting for element invisibility: {}", locator);
        return getWait(driver, DEFAULT_TIMEOUT).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Thread sleep interrupted: {}", e.getMessage());
        }
    }
}
