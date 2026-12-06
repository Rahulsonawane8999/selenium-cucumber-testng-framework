package com.saucedemo.context;

import com.saucedemo.driver.DriverFactory;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutCompletePage;
import com.saucedemo.pages.CheckoutInformationPage;
import com.saucedemo.pages.CheckoutOverviewPage;
import com.saucedemo.pages.HeaderComponent;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductDetailsPage;
import com.saucedemo.pages.ProductsPage;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

/**
 * Shared state for a single scenario. PicoContainer creates one instance per scenario and
 * injects it into every step-definition class (dependency injection), so steps in different
 * classes can share page objects and data without static variables.
 */
public class TestContext {

    private final Map<String, Object> scenarioData = new HashMap<>();

    public WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    public LoginPage loginPage() {
        return new LoginPage(getDriver());
    }

    public ProductsPage productsPage() {
        return new ProductsPage(getDriver());
    }

    public ProductDetailsPage productDetailsPage() {
        return new ProductDetailsPage(getDriver());
    }

    public HeaderComponent header() {
        return new HeaderComponent(getDriver());
    }

    public CartPage cartPage() {
        return new CartPage(getDriver());
    }

    public CheckoutInformationPage checkoutInformationPage() {
        return new CheckoutInformationPage(getDriver());
    }

    public CheckoutOverviewPage checkoutOverviewPage() {
        return new CheckoutOverviewPage(getDriver());
    }

    public CheckoutCompletePage checkoutCompletePage() {
        return new CheckoutCompletePage(getDriver());
    }

    public void put(String key, Object value) {
        scenarioData.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) scenarioData.get(key);
    }
}
