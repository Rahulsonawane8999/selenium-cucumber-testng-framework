package com.saucedemo.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Re-runs only the scenarios that failed in the last TestRunner execution:
 *   mvn test -Dsuite=testng-rerun.xml
 */
@CucumberOptions(
        features = "@test-output/failed_scenarios.txt",
        glue = {"com.saucedemo.stepdefinitions", "com.saucedemo.hooks"},
        plugin = {
                "pretty",
                "html:test-output/cucumber-reports/cucumber-rerun.html"
        },
        monochrome = true
)
public class FailedTestRunner extends AbstractTestNGCucumberTests {
}
