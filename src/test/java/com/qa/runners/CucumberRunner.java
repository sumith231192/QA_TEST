package com.qa.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * CucumberRunner — JUnit 4 entry point for all Cucumber scenarios.
 *
 * Reports generated:
 *  1. html  → target/cucumber-reports/cucumber-html-report/index.html
 *             Built-in Cucumber HTML — screenshots embedded inline per step via scenario.attach()
 *
 *  2. json  → target/cucumber-reports/cucumber.json
 *             Consumed by masterthought (mvn verify) to produce rich HTML at:
 *             target/cucumber-html-reports/overview-features.html
 *
 *  3. junit → target/cucumber-reports/cucumber-junit.xml
 *             For CI pipeline (Jenkins/GitHub Actions) test result publishing
 *
 * Run by tag:
 *   Example : mvn test -Dcucumber.filter.tags="@Task1"
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue     = {"com.qa.stepdefs", "com.qa.hooks"},
        plugin   = {
                "pretty",
                "html:target/cucumber-reports/cucumber-html-report/cucumberReport.html",
                "json:target/cucumber-reports/cucumber.json",
                "junit:target/cucumber-reports/cucumber-junit.xml"
        },
        tags      = "@Security",
        monochrome = true
)
public class CucumberRunner {

}
