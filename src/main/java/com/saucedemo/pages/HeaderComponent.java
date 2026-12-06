package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Header shown on every page after login: cart icon, cart badge and the burger (side) menu. */
public class HeaderComponent extends BasePage {

    private static final By CART_LINK = By.cssSelector("[data-test='shopping-cart-link']");
    private static final By CART_BADGE = By.cssSelector("[data-test='shopping-cart-badge']");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");
    private static final By RESET_APP_LINK = By.id("reset_sidebar_link");
    private static final By CLOSE_MENU_BUTTON = By.id("react-burger-cross-btn");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }

    public int getCartBadgeCount() {
        return isDisplayed(CART_BADGE) ? Integer.parseInt(text(CART_BADGE)) : 0;
    }

    public LoginPage logout() {
        click(MENU_BUTTON);
        click(LOGOUT_LINK);
        return new LoginPage(driver);
    }

    public void resetAppState() {
        click(MENU_BUTTON);
        click(RESET_APP_LINK);
        click(CLOSE_MENU_BUTTON);
    }
}
