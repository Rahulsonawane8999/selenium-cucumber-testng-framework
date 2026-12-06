package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {

    private static final By COMPLETE_HEADER = By.cssSelector("[data-test='complete-header']");
    private static final By COMPLETE_TEXT = By.cssSelector("[data-test='complete-text']");
    private static final By BACK_HOME_BUTTON = By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public String getConfirmationHeader() {
        return text(COMPLETE_HEADER);
    }

    public String getConfirmationText() {
        return text(COMPLETE_TEXT);
    }

    public ProductsPage backHome() {
        click(BACK_HOME_BUTTON);
        return new ProductsPage(driver);
    }
}
