package com.saucedemo.pages;

import com.saucedemo.config.ConfigReader;
import com.saucedemo.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Parent of every page object. Holds the driver, explicit waits and the
 * reusable actions (click, type, read text) so page classes only describe locators and behaviour.
 */
public abstract class BasePage {

    private static final String ACTION_COLOR = "red";
    private static final String VERIFY_COLOR = "limegreen";
    private static final By PAGE_TITLE = By.cssSelector("[data-test='title']");

    protected final WebDriver driver;
    protected final WaitUtils wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    protected void click(By locator) {
        WebElement element = wait.clickable(locator);
        highlight(element, ACTION_COLOR);
        element.click();
    }

    protected void type(By locator, String text) {
        WebElement element = wait.visible(locator);
        highlight(element, ACTION_COLOR);
        element.clear();
        element.sendKeys(text);
    }

    protected String text(By locator) {
        WebElement element = wait.visible(locator);
        highlight(element, VERIFY_COLOR);
        return element.getText().trim();
    }

    /**
     * Demo mode (-Ddemo.mode=true): outlines the element (red = action, green = verification)
     * and pauses so a person can follow the test visually. No effect in normal runs.
     */
    protected void highlight(WebElement element, String color) {
        if (!ConfigReader.getBoolean("demo.mode")) {
            return;
        }
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});"
                        + "arguments[0].style.outline='4px solid " + color + "';"
                        + "arguments[0].style.outlineOffset='2px';", element);
        try {
            Thread.sleep(ConfigReader.getInt("demo.delay.ms"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].style.outline='';", element);
    }

    /** Waits up to the explicit timeout for the element; returns false instead of throwing. */
    protected boolean waitUntilVisible(By locator) {
        try {
            wait.visible(locator);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean isDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElement(locator).isDisplayed();
    }

    public String getPageTitle() {
        return text(PAGE_TITLE);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
