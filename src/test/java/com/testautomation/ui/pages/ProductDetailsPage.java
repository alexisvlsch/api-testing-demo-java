package com.testautomation.ui.pages;

import com.testautomation.ui.components.HeaderComponent;
import com.testautomation.ui.support.Products;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductDetailsPage extends BasePage {
    private static final By BACK_BUTTON = By.id("back-to-products");
    private static final By NAME        = By.cssSelector("[data-test='inventory-item-name']");
    private static final By DESCRIPTION = By.cssSelector("[data-test='inventory-item-desc']");
    private static final By PRICE       = By.cssSelector("[data-test='inventory-item-price']");
    private static final By ADD_TO_CART = By.id("add-to-cart");
    private static final By REMOVE      = By.id("remove");
    // Unique to the details page (back-to-products is also on the checkout complete page).
    private static final By DETAILS_CONTAINER = By.id("inventory_item_container");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
        actions.waitUntil(ExpectedConditions.visibilityOfElementLocated(DETAILS_CONTAINER));
        log.info("Product details page loaded");
    }

    public String name() {
        return actions.textOf(NAME);
    }

    public String description() {
        return actions.textOf(DESCRIPTION);
    }

    public double price() {
        return Products.parsePrice(actions.textOf(PRICE));
    }

    public ProductDetailsPage addToCart() {
        actions.click(ADD_TO_CART);
        return this;
    }

    public ProductDetailsPage removeFromCart() {
        actions.click(REMOVE);
        return this;
    }

    public InventoryPage backToProducts() {
        actions.click(BACK_BUTTON);
        return new InventoryPage(driver);
    }

    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }
}