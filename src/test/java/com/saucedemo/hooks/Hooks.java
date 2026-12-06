package com.saucedemo.hooks;

import com.saucedemo.driver.DriverFactory;
import com.saucedemo.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Hooks {

    private static final Logger LOG = LogManager.getLogger(Hooks.class);

    @Before(order = 0)
    public void setUp(Scenario scenario) {
        LOG.info("===== START: {} {}", scenario.getName(), scenario.getSourceTagNames());
        DriverFactory.initDriver();
    }

    /** Attaches a screenshot to the Cucumber and Extent reports whenever a step fails. */
    @AfterStep
    public void screenshotOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            byte[] screenshot = ScreenshotUtils.capture(DriverFactory.getDriver());
            scenario.attach(screenshot, "image/png", "Failure - " + scenario.getName());
        }
    }

    /** Attaches a final-state screenshot for passed scenarios too, as evidence in the report. */
    @After(order = 1)
    public void finalScreenshot(Scenario scenario) {
        if (!scenario.isFailed()) {
            byte[] screenshot = ScreenshotUtils.capture(DriverFactory.getDriver());
            scenario.attach(screenshot, "image/png", "Final state - " + scenario.getName());
        }
    }

    @After(order = 0)
    public void tearDown(Scenario scenario) {
        LOG.info("===== END: {} -> {}", scenario.getName(), scenario.getStatus());
        DriverFactory.quitDriver();
    }
}
