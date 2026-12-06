package com.saucedemo.pages;

import com.saucedemo.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;
import java.util.List;

/** Checkout step two: order summary with item total, tax and grand total. */
public class CheckoutOverviewPage extends BasePage {

    private static final By ITEM_NAME = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_PRICE = By.cssSelector("[data-test='inventory-item-price']");
    private static final By SUBTOTAL = By.cssSelector("[data-test='subtotal-label']");
    private static final By TAX = By.cssSelector("[data-test='tax-label']");
    private static final By TOTAL = By.cssSelector("[data-test='total-label']");
    private static final By FINISH_BUTTON = By.id("finish");
    private static final By CANCEL_BUTTON = By.id("cancel");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getItemNames() {
        return wait.allVisible(ITEM_NAME).stream().map(e -> e.getText().trim()).toList();
    }

    public BigDecimal getSumOfItemPrices() {
        return wait.allVisible(ITEM_PRICE).stream()
                .map(e -> PriceUtils.parse(e.getText()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getItemTotal() {
        return PriceUtils.parse(text(SUBTOTAL));
    }

    public BigDecimal getTax() {
        return PriceUtils.parse(text(TAX));
    }

    public BigDecimal getTotal() {
        return PriceUtils.parse(text(TOTAL));
    }

    public CheckoutCompletePage finish() {
        click(FINISH_BUTTON);
        return new CheckoutCompletePage(driver);
    }

    public ProductsPage cancel() {
        click(CANCEL_BUTTON);
        return new ProductsPage(driver);
    }
}
