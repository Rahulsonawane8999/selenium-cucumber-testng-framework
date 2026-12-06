package com.saucedemo.stepdefinitions;

import com.saucedemo.context.TestContext;
import com.saucedemo.pages.CheckoutOverviewPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.HashSet;
import java.util.List;

public class CheckoutSteps {

    private final TestContext context;

    public CheckoutSteps(TestContext context) {
        this.context = context;
    }

    @When("the user proceeds to checkout")
    public void theUserProceedsToCheckout() {
        context.cartPage().checkout();
    }

    @When("the user enters checkout information {string}, {string} and {string}")
    public void theUserEntersCheckoutInformation(String firstName, String lastName, String postalCode) {
        context.checkoutInformationPage().fillInformation(firstName, lastName, postalCode);
    }

    @When("the user continues to the overview")
    public void theUserContinuesToOverview() {
        context.checkoutInformationPage().continueToOverview();
    }

    @When("the user clicks continue on the information page")
    public void theUserClicksContinue() {
        context.checkoutInformationPage().clickContinue();
    }

    @When("the user cancels checkout")
    public void theUserCancelsCheckout() {
        context.checkoutInformationPage().cancel();
    }

    @When("the user cancels on the overview page")
    public void theUserCancelsOnOverview() {
        context.checkoutOverviewPage().cancel();
    }

    @When("the user finishes the order")
    public void theUserFinishesTheOrder() {
        context.checkoutOverviewPage().finish();
    }

    @When("the user clicks back home")
    public void theUserClicksBackHome() {
        context.checkoutCompletePage().backHome();
    }

    @Then("the overview should list the following products:")
    public void theOverviewShouldList(List<String> expectedProducts) {
        List<String> actual = context.checkoutOverviewPage().getItemNames();
        Assert.assertEquals(actual.size(), expectedProducts.size(), "Overview item count mismatch: " + actual);
        Assert.assertEquals(new HashSet<>(actual), new HashSet<>(expectedProducts), "Overview items mismatch");
    }

    @Then("the item total should equal the sum of the product prices")
    public void itemTotalShouldEqualSumOfPrices() {
        CheckoutOverviewPage overview = context.checkoutOverviewPage();
        Assert.assertEquals(overview.getItemTotal(), overview.getSumOfItemPrices(),
                "Item total does not match the sum of product prices");
    }

    @Then("the total should equal item total plus tax")
    public void totalShouldEqualItemTotalPlusTax() {
        CheckoutOverviewPage overview = context.checkoutOverviewPage();
        Assert.assertEquals(overview.getTotal(), overview.getItemTotal().add(overview.getTax()),
                "Total does not equal item total + tax");
    }

    @Then("the order confirmation header should be {string}")
    public void theOrderConfirmationHeaderShouldBe(String expectedHeader) {
        Assert.assertEquals(context.checkoutCompletePage().getConfirmationHeader(), expectedHeader,
                "Order confirmation header mismatch");
    }

    @Then("the order confirmation text should be {string}")
    public void theOrderConfirmationTextShouldBe(String expectedText) {
        Assert.assertEquals(context.checkoutCompletePage().getConfirmationText(), expectedText,
                "Order confirmation text mismatch");
    }

    @Then("the checkout error message should be {string}")
    public void theCheckoutErrorMessageShouldBe(String expectedError) {
        Assert.assertEquals(context.checkoutInformationPage().getErrorMessage(), expectedError,
                "Checkout error message mismatch");
    }
}
