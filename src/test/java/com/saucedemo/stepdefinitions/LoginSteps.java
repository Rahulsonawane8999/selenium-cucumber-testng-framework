package com.saucedemo.stepdefinitions;

import com.saucedemo.config.ConfigReader;
import com.saucedemo.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class LoginSteps {

    private final TestContext context;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is on the login page")
    public void theUserIsOnTheLoginPage() {
        context.loginPage().open();
    }

    @Given("the user is logged in as {string}")
    public void theUserIsLoggedInAs(String username) {
        boolean loaded = context.loginPage().open()
                .loginAs(username, ConfigReader.password())
                .isLoaded();
        Assert.assertTrue(loaded, "Products page did not load after login as " + username);
    }

    @When("the user logs in with username {string} and the valid password")
    public void theUserLogsInWithValidPassword(String username) {
        context.loginPage().loginAs(username, ConfigReader.password());
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsInWithUsernameAndPassword(String username, String password) {
        context.loginPage().loginAs(username, password);
    }

    @When("the user opens the inventory page directly without logging in")
    public void theUserOpensInventoryDirectly() {
        context.getDriver().get(ConfigReader.baseUrl() + "inventory.html");
    }

    @When("the user logs out")
    public void theUserLogsOut() {
        context.header().logout();
    }

    @Then("the user should be redirected to the products page")
    public void theUserShouldBeOnProductsPage() {
        Assert.assertTrue(context.productsPage().isLoaded(), "Products page is not displayed");
    }

    @Then("the page title should be {string}")
    public void thePageTitleShouldBe(String expectedTitle) {
        Assert.assertEquals(context.productsPage().getPageTitle(), expectedTitle, "Page title mismatch");
    }

    @Then("the login error message should be {string}")
    public void theLoginErrorMessageShouldBe(String expectedError) {
        Assert.assertEquals(context.loginPage().getErrorMessage(), expectedError, "Login error message mismatch");
    }

    @Then("the login page should be displayed")
    public void theLoginPageShouldBeDisplayed() {
        Assert.assertTrue(context.loginPage().isLoginPageDisplayed(), "Login page is not displayed");
    }
}
