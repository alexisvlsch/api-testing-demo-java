package com.testautomation.ui.components;

import com.testautomation.ui.pages.CartPage;
import com.testautomation.ui.pages.LoginPage;
import com.testautomation.ui.support.UiActions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Header shown on every page after login (burger menu + cart).
 * Not a page: extends nothing, pages HAVE one (composition).
 * In a page: public HeaderComponent header() { return new HeaderComponent(driver); }
 */
public class HeaderComponent {
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By MENU_PANEL  = By.cssSelector(".bm-menu-wrap");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");
    private static final By RESET_LINK  = By.id("reset_sidebar_link");
    private static final By CART_LINK   = By.cssSelector("[data-test='shopping-cart-link']");
    private static final By CART_BADGE  = By.cssSelector("[data-test='shopping-cart-badge']");

    private final WebDriver driver;
    private final UiActions actions;

    public HeaderComponent(WebDriver driver) {
        this.driver = driver;
        this.actions = new UiActions(driver);
    }

    /** Opens the burger menu. Call it only when the menu is closed. */
    public void openMenu() {
        actions.click(MENU_BUTTON);
        actions.waitUntil(ExpectedConditions.attributeToBe(MENU_PANEL, "aria-hidden", "false"));
    }

    /** Logs out and returns the login page (its constructor waits for the login button). */
    public LoginPage logout() {
        openMenu();
        actions.click(LOGOUT_LINK);
        return new LoginPage(driver);
    }

    /** Empties the cart. The menu stays open afterwards. */
    public void resetAppState() {
        openMenu();
        actions.click(RESET_LINK);
    }

    public CartPage goToCart() {
        actions.click(CART_LINK);
        actions.waitForUrlContains("cart.html");
        return new CartPage(driver);
    }

    /** Number shown in the cart badge, 0 when there is no badge. */
    public int cartCount() {
        if (!actions.isVisible(CART_BADGE)) {
            return 0;
        }
        return Integer.parseInt(actions.textOf(CART_BADGE).trim());
    }
}