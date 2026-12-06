package com.saucedemo.pages;

import com.saucedemo.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;

/** Inventory page shown after a successful login. */
public class ProductsPage extends BasePage {

    private static final By INVENTORY_LIST = By.cssSelector("[data-test='inventory-list']");
    private static final By INVENTORY_ITEM = By.cssSelector("[data-test='inventory-item']");
    private static final By ITEM_NAME = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_PRICE = By.cssSelector("[data-test='inventory-item-price']");
    private static final By ITEM_BUTTON = By.cssSelector("button.btn_inventory");
    private static final By SORT_DROPDOWN = By.cssSelector("[data-test='product-sort-container']");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    /** Waits for the URL first, so an element from the previous page is never matched. */
    public boolean isLoaded() {
        try {
            wait.urlContains("inventory.html");
        } catch (TimeoutException e) {
            return false;
        }
        return waitUntilVisible(INVENTORY_LIST);
    }

    public int getProductCount() {
        return wait.allVisible(INVENTORY_ITEM).size();
    }

    public List<String> getProductNames() {
        return wait.allVisible(ITEM_NAME).stream().map(e -> e.getText().trim()).toList();
    }

    public List<BigDecimal> getProductPrices() {
        return wait.allVisible(ITEM_PRICE).stream().map(e -> PriceUtils.parse(e.getText())).toList();
    }

    /**
     * @param option visible text of the sort dropdown, e.g. "Name (Z to A)" or "Price (low to high)"
     */
    public ProductsPage sortBy(String option) {
        new Select(wait.visible(SORT_DROPDOWN)).selectByVisibleText(option);
        return this;
    }

    public ProductsPage addToCart(String productName) {
        WebElement button = findProductCard(productName).findElement(ITEM_BUTTON);
        if (!button.getText().equalsIgnoreCase("Add to cart")) {
            throw new IllegalStateException(productName + " is already in the cart");
        }
        button.click();
        return this;
    }

    public ProductsPage removeFromCart(String productName) {
        findProductCard(productName).findElement(ITEM_BUTTON).click();
        return this;
    }

    public String getButtonText(String productName) {
        return findProductCard(productName).findElement(ITEM_BUTTON).getText().trim();
    }

    public BigDecimal getPriceOf(String productName) {
        return PriceUtils.parse(findProductCard(productName).findElement(ITEM_PRICE).getText());
    }

    public ProductDetailsPage openProduct(String productName) {
        findProductCard(productName).findElement(ITEM_NAME).click();
        return new ProductDetailsPage(driver);
    }

    private WebElement findProductCard(String productName) {
        return wait.allVisible(INVENTORY_ITEM).stream()
                .filter(card -> card.findElement(ITEM_NAME).getText().trim().equals(productName))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Product not found on page: " + productName));
    }
}
