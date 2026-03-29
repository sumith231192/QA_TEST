package com.qa.utils;

import io.cucumber.java.Scenario;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotHelper — screenshot capture and Cucumber report attachment utilities.
 *
 * Methods:
 *  capture(driver)                          → saves PNG to disk, returns file path
 *  captureAsBytes(driver)                   → returns raw PNG bytes
 *  attachToScenario(scenario, screenshotPath) → reads saved PNG from disk and attaches
 *                                               it inline to the Cucumber HTML report
 */
public class ScreenshotHelper {

    private static final Logger logger = LogManager.getLogger(ScreenshotHelper.class);
    private static final String SCREENSHOT_DIR = ConfigReader.get("screenshot.path", "./screenshots/");

    private ScreenshotHelper() {}

    // ─── CAPTURE TO DISK ─────────────────────────────────────────────────────

    /**
     * Captures the current browser state as a PNG and saves to the screenshots folder.
     * Filename is a pure timestamp — no caller-supplied name required.
     * Example: screenshots/20260328_163210_847.png
     *
     * @param driver active WebDriver instance
     * @return absolute path of the saved file, or null on failure
     */
    public static String capture(WebDriver driver) {
        if (driver == null) {
            logger.warn("Cannot capture screenshot — driver is null.");
            return null;
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
        String filePath  = SCREENSHOT_DIR + timestamp + ".png";

        try {
            File destDir = new File(SCREENSHOT_DIR);
            if (!destDir.exists()) destDir.mkdirs();

            File srcFile  = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destFile = new File(filePath);
            FileUtils.copyFile(srcFile, destFile);
            logger.info("Screenshot saved: {}", destFile.getAbsolutePath());
            return destFile.getAbsolutePath();
        } catch (IOException e) {
            logger.error("Failed to save screenshot '{}': {}", filePath, e.getMessage());
            return null;
        }
    }

    // ─── CAPTURE AS BYTES ────────────────────────────────────────────────────

    /**
     * Captures the current browser state as raw PNG bytes.
     * Used by Hooks for direct embedding into the Cucumber HTML report.
     *
     * @param driver active WebDriver instance
     * @return PNG byte array, or empty array on failure
     */
    public static byte[] captureAsBytes(WebDriver driver) {
        if (driver == null) return new byte[0];
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            logger.error("Failed to capture screenshot bytes: {}", e.getMessage());
            return new byte[0];
        }
    }

    // ─── ATTACH SAVED FILE TO CUCUMBER SCENARIO ──────────────────────────────

    /**
     * Reads a previously saved screenshot from disk and attaches it inline
     * to the current Cucumber scenario in the HTML report.
     *
     * Usage example (from a step definition or hook):
     *
     *   String path = ScreenshotHelper.capture(driver);
     *   ScreenshotHelper.attachToScenario(scenario, path);
     *
     * Or with any externally saved path:
     *
     *   ScreenshotHelper.attachToScenario(scenario, "screenshots/20260328_163210_847.png");
     *
     * @param scenario       the active Cucumber Scenario object
     * @param screenshotPath absolute or relative path to the PNG file on disk
     */
    public static void attachToScenario(Scenario scenario, String screenshotPath) {
        if (scenario == null) {
            logger.warn("attachToScenario — scenario is null, skipping attach.");
            return;
        }
        if (screenshotPath == null || screenshotPath.isEmpty()) {
            logger.warn("attachToScenario — screenshotPath is null/empty, skipping attach.");
            return;
        }

        File screenshotFile = new File(screenshotPath);
        if (!screenshotFile.exists()) {
            logger.warn("attachToScenario — file not found at path: {}", screenshotPath);
            return;
        }

        try {
            byte[] fileBytes = FileUtils.readFileToByteArray(screenshotFile);
            // Attach inline — Cucumber HTML report renders image/png as an embedded screenshot
            scenario.attach(fileBytes, "image/png", "Screenshot | " + scenario.getName());
            logger.info("Screenshot attached to scenario '{}' from path: {}",
                    scenario.getName(), screenshotPath);
        } catch (IOException e) {
            logger.error("Failed to read screenshot file for attach '{}': {}", screenshotPath, e.getMessage());
        }
    }

    // ─── CAPTURE + ATTACH IN ONE CALL ────────────────────────────────────────

    /**
     * Convenience method — captures a screenshot, saves to disk, and immediately
     * attaches it to the Cucumber scenario in one single call.
     *
     * Usage:
     *   ScreenshotHelper.captureAndAttach(driver, scenario);
     *
     * @param driver   active WebDriver instance
     * @param scenario the active Cucumber Scenario object
     * @return absolute path of the saved screenshot, or null on failure
     */
    public static String captureAndAttach(WebDriver driver, Scenario scenario) {
        String path = capture(driver);
        if (path != null) {
            attachToScenario(scenario, path);
        }
        return path;
    }
}
