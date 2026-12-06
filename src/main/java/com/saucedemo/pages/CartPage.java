package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage extends BasePage {

    private static final By CART_ITEM = By.cssSelector("[data-test='inventory-item']");
    private static final By ITEM_NAME = By.cssSelector("[data-test='inventory-item-name']");
    private static final By REMOVE_BUTTON = By.cssSelector("button.cart_button");
    private static final By CHECKOUT_BUTTON = By.id("checkout");
    private static final By CONTINUE_SHOPPING_BUTTON = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getCartItemNames() {
        wait.visible(CHECKOUT_BUTTON);
        return driver.findElements(ITEM_NAME).stream().map(e -> e.getText().trim()).toList();
    }

    public int getCartItemCount() {
        wait.visible(CHECKOUT_BUTTON);
        return driver.findElements(CART_ITEM).size();
    }

    public CartPage removeItem(String productName) {
        WebElement item = driver.findElements(CART_ITEM).stream()
                .filter(e -> e.findElement(ITEM_NAME).getText().trim().equals(productName))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Product not in cart: " + productName));
        item.findElement(REMOVE_BUTTON).click();
        return this;
    }

    public CheckoutInformationPage checkout() {
        click(CHECKOUT_BUTTON);
        return new CheckoutInformationPage(driver);
    }

    public ProductsPage continueShopping() {
        click(CONTINUE_SHOPPING_BUTTON);
        return new ProductsPage(driver);
    }
}
