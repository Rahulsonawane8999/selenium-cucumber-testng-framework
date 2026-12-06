package com.saucedemo.stepdefinitions;

import com.saucedemo.context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.HashSet;
import java.util.List;

public class CartSteps {

    private final TestContext context;

    public CartSteps(TestContext context) {
        this.context = context;
    }

    @When("the user adds {string} to the cart")
    public void theUserAddsProductToCart(String productName) {
        context.productsPage().addToCart(productName);
    }

    @When("the user adds the following products to the cart:")
    public void theUserAddsProductsToCart(List<String> productNames) {
        productNames.forEach(name -> context.productsPage().addToCart(name));
    }

    @When("the user removes {string} from the inventory page")
    public void theUserRemovesFromInventory(String productName) {
        context.productsPage().removeFromCart(productName);
    }

    @When("the user opens the cart")
    public void theUserOpensTheCart() {
        context.header().openCart();
    }

    @When("the user removes {string} from the cart")
    public void theUserRemovesFromCart(String productName) {
        context.cartPage().removeItem(productName);
    }

    @When("the user clicks continue shopping")
    public void theUserClicksContinueShopping() {
        context.cartPage().continueShopping();
    }

    @When("the user resets the app state from the menu")
    public void theUserResetsAppState() {
        context.header().resetAppState();
    }

    @Then("the cart badge should show {int}")
    public void theCartBadgeShouldShow(int expectedCount) {
        Assert.assertEquals(context.header().getCartBadgeCount(), expectedCount, "Cart badge count mismatch");
    }

    @Then("the button for {string} should change to {string}")
    public void theButtonShouldChangeTo(String productName, String expectedText) {
        Assert.assertEquals(context.productsPage().getButtonText(productName), expectedText,
                "Unexpected button text for " + productName);
    }

    @Then("the cart should contain only the following products:")
    public void theCartShouldContainOnly(List<String> expectedProducts) {
        List<String> actual = context.cartPage().getCartItemNames();
        Assert.assertEquals(context.cartPage().getCartItemCount(), expectedProducts.size(),
                "Cart item count mismatch: " + actual);
        Assert.assertEquals(new HashSet<>(actual), new HashSet<>(expectedProducts), "Cart contents mismatch");
    }
}
