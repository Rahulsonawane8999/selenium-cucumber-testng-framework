package com.saucedemo.pages;

import com.saucedemo.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Parent of every page object. Holds the driver, explicit waits and the
 * reusable actions (click, type, read text) so page classes only describe locators and behaviour.
 */
public abstract class BasePage {

    private static final By PAGE_TITLE = By.cssSelector("[data-test='title']");

    protected final WebDriver driver;
    protected final WaitUtils wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    protected void click(By locator) {
        wait.clickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement element = wait.visible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String text(By locator) {
        return wait.visible(locator).getText().trim();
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
