package com.saucedemo.pages;

import com.saucedemo.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

public class ProductDetailsPage extends BasePage {

    private static final By NAME = By.cssSelector("[data-test='inventory-item-name']");
    private static final By DESCRIPTION = By.cssSelector("[data-test='inventory-item-desc']");
    private static final By PRICE = By.cssSelector("[data-test='inventory-item-price']");
    private static final By ADD_TO_CART = By.id("add-to-cart");
    private static final By BACK_BUTTON = By.id("back-to-products");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public String getName() {
        return text(NAME);
    }

    public String getDescription() {
        return text(DESCRIPTION);
    }

    public BigDecimal getPrice() {
        return PriceUtils.parse(text(PRICE));
    }

    public ProductDetailsPage addToCart() {
        click(ADD_TO_CART);
        return this;
    }

    public ProductsPage backToProducts() {
        click(BACK_BUTTON);
        return new ProductsPage(driver);
    }
}
