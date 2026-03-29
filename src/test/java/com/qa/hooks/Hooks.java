package com.qa.hooks;

import com.qa.utils.ConfigReader;
import com.qa.utils.DriverManager;
import com.qa.utils.ScreenshotHelper;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Hooks — Cucumber lifecycle hooks.
 *
 * Screenshot strategy (reliable, no third-party adapter needed):
 *
 *  @AfterStep → captures screenshot on EVERY failed step and attaches it to the
 *               Cucumber HTML report inline via scenario.attach(bytes, "image/png", label).
 *               The screenshot appears directly under the failed step in the report.
 *
 *  @After     → captures a final screenshot at scenario end if failed (catches
 *               scenarios where the last step fails without triggering @AfterStep first).
 *
 * The built-in Cucumber HTML report (html plugin) natively renders image/png
 * attachments as inline screenshots — no Extent adapter required.
 */
public class Hooks {

    private static final Logger logger = LogManager.getLogger(Hooks.class);

    private static final boolean SCREENSHOT_ON_FAILURE =
            Boolean.parseBoolean(ConfigReader.get("screenshot.on.failure", "true"));
    public static Scenario scenario;
    // ─── BEFORE SCENARIO ─────────────────────────────────────────────────────

    @Before(order = 1)
    public void setUp(Scenario scenario) {
        this.scenario = scenario;
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        logger.info("▶  SCENARIO: {}", scenario.getName());
        logger.info("   Tags    : {}", scenario.getSourceTagNames());
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        DriverManager.initDriver();
    }

    // ─── AFTER EACH STEP ─────────────────────────────────────────────────────

    /**
     * Fires after EVERY step.
     * When a step fails, captures the browser state at that exact moment
     * and attaches it to the Cucumber HTML report under that step.
     *
     * This is the KEY hook — it ties the screenshot to the specific failing step,
     * not just the end of the scenario.
     */
    @AfterStep
    public void afterEachStep(Scenario scenario) {
        if (scenario.isFailed() && SCREENSHOT_ON_FAILURE) {
            logger.warn("  ↳ Step FAILED — capturing screenshot and attaching to report.");
            attachScreenshotToReport(scenario, "Step Failure");
        }
    }

    // ─── AFTER SCENARIO ──────────────────────────────────────────────────────

    /**
     * Fires after the whole scenario completes.
     * Captures a final screenshot if the scenario failed.
     * Also saves a timestamped copy to disk for archiving.
     */
    @After(order = 1)
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed() && SCREENSHOT_ON_FAILURE) {
            logger.warn("Scenario FAILED — attaching final screenshot to report.");
            attachScreenshotToReport(scenario, "Scenario Failure — Final State");
            // Save a timestamped copy to disk for archiving
            ScreenshotHelper.capture(DriverManager.getDriver());
        }

        String status = scenario.isFailed() ? "❌ FAILED" : "✅ PASSED";
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        logger.info("■  SCENARIO END: {} [{}]", scenario.getName(), status);
        logger.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        DriverManager.quitDriver();
    }

    // ─── PRIVATE HELPER ──────────────────────────────────────────────────────

    /**
     * Captures the current browser screenshot as PNG bytes and attaches it
     * directly to the Cucumber scenario using scenario.attach().
     *
     * The Cucumber HTML report renders "image/png" attachments as inline
     * screenshots — no file path, no broken links, fully self-contained.
     *
     * @param scenario  current Cucumber scenario
     * @param label     label shown in the report under the screenshot
     */
    public void attachScreenshotToReport(Scenario scenario, String label) {
        try {
            byte[] screenshot = ScreenshotHelper.captureAsBytes(DriverManager.getDriver());

            if (screenshot != null && screenshot.length > 0) {
                // This single line is all that's needed — Cucumber HTML renders it inline
                scenario.attach(screenshot, "image/png", label + " | " + scenario.getName());
                logger.info("Screenshot attached to report — label: '{}'", label);
            } else {
                logger.warn("Screenshot was empty — nothing attached.");
            }

        } catch (Exception e) {
            logger.error("Failed to capture/attach screenshot: {}", e.getMessage(), e);
        }
    }
}
