package com.testautomation.ui.pages;

import com.testautomation.ui.components.HeaderComponent;
import com.testautomation.ui.support.Products;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class CartPage extends BasePage {
    private static final By CART_LIST         = By.cssSelector("[data-test='cart-list']");
    private static final By ITEM_NAMES        = By.cssSelector("[data-test='inventory-item-name']");
    private static final By CONTINUE_SHOPPING = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
        actions.waitUntil(ExpectedConditions.visibilityOfElementLocated(CART_LIST));
        log.info("Cart page loaded");
    }

    public List<String> itemNames() {
        return actions.textsOf(ITEM_NAMES);
    }

    public int itemCount() {
        return itemNames().size();
    }

    public CartPage removeItem(String productName) {
        By removeButton = By.cssSelector("[data-test='remove-" + Products.slug(productName) + "']");
        actions.click(removeButton);
        // The item disappears from the list: wait for it so the next read is up to date.
        actions.waitUntil(ExpectedConditions.invisibilityOfElementLocated(removeButton));
        return this;
    }

    public InventoryPage continueShopping() {
        actions.click(CONTINUE_SHOPPING);
        return new InventoryPage(driver);
    }

    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }
}