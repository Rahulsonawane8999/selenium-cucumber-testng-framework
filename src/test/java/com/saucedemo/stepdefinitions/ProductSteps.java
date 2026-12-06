package com.saucedemo.stepdefinitions;

import com.saucedemo.context.TestContext;
import com.saucedemo.pages.ProductDetailsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ProductSteps {

    private static final String SELECTED_PRODUCT_PRICE = "selectedProductPrice";

    private final TestContext context;

    public ProductSteps(TestContext context) {
        this.context = context;
    }

    @Then("{int} products should be displayed")
    public void productsShouldBeDisplayed(int expectedCount) {
        Assert.assertEquals(context.productsPage().getProductCount(), expectedCount, "Product count mismatch");
    }

    @When("the user sorts products by {string}")
    public void theUserSortsProductsBy(String option) {
        context.productsPage().sortBy(option);
    }

    @Then("the products should be sorted by name in {word} order")
    public void productsShouldBeSortedByName(String direction) {
        List<String> actual = context.productsPage().getProductNames();
        List<String> expected = new ArrayList<>(actual);
        expected.sort(comparator(direction, Comparator.<String>naturalOrder()));
        Assert.assertEquals(actual, expected, "Products are not sorted by name " + direction);
    }

    @Then("the products should be sorted by price in {word} order")
    public void productsShouldBeSortedByPrice(String direction) {
        List<BigDecimal> actual = context.productsPage().getProductPrices();
        List<BigDecimal> expected = new ArrayList<>(actual);
        expected.sort(comparator(direction, Comparator.<BigDecimal>naturalOrder()));
        Assert.assertEquals(actual, expected, "Products are not sorted by price " + direction);
    }

    @When("the user opens the product details of {string}")
    public void theUserOpensProductDetails(String productName) {
        context.put(SELECTED_PRODUCT_PRICE, context.productsPage().getPriceOf(productName));
        context.productsPage().openProduct(productName);
    }

    @Then("the product details page should show {string} with the same price as the inventory")
    public void productDetailsShouldMatch(String productName) {
        ProductDetailsPage details = context.productDetailsPage();
        BigDecimal inventoryPrice = context.get(SELECTED_PRODUCT_PRICE);
        Assert.assertEquals(details.getName(), productName, "Product name mismatch on details page");
        Assert.assertEquals(details.getPrice(), inventoryPrice, "Product price mismatch on details page");
        Assert.assertFalse(details.getDescription().isBlank(), "Product description is empty");
    }

    @When("the user adds the product to the cart from the details page")
    public void theUserAddsFromDetailsPage() {
        context.productDetailsPage().addToCart();
    }

    @When("the user goes back to the products page")
    public void theUserGoesBackToProducts() {
        context.productDetailsPage().backToProducts();
    }

    private static <T> Comparator<T> comparator(String direction, Comparator<T> natural) {
        return switch (direction.toLowerCase()) {
            case "ascending" -> natural;
            case "descending" -> natural.reversed();
            default -> throw new IllegalArgumentException("Unknown sort direction: " + direction);
        };
    }
}
