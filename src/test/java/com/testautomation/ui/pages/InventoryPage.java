package com.testautomation.ui.pages;

import com.testautomation.ui.components.HeaderComponent;
import com.testautomation.ui.support.Products;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class InventoryPage extends BasePage {
    private static final By INVENTORY_LIST = By.cssSelector("[data-test='inventory-list']");
    private static final By TITLE          = By.cssSelector("[data-test='title']");
    private static final By ITEM_NAMES     = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_PRICES    = By.cssSelector("[data-test='inventory-item-price']");
    private static final By SORT_SELECT    = By.cssSelector("[data-test='product-sort-container']");

    public InventoryPage(WebDriver driver) {
        super(driver);
        actions.waitUntil(ExpectedConditions.visibilityOfElementLocated(INVENTORY_LIST));
        log.info("Inventory page loaded");
    }

    public String title() {
        return actions.textOf(TITLE);
    }

    public List<String> productNames() {
        return actions.textsOf(ITEM_NAMES);
    }

    public List<Double> productPrices() {
        return actions.textsOf(ITEM_PRICES).stream().map(Products::parsePrice).toList();
    }

    /** optionValue: "az", "za", "lohi" (price low to high) or "hilo" (price high to low). */
    public InventoryPage sortBy(String optionValue) {
        actions.selectByValue(SORT_SELECT, optionValue);
        return this;
    }

    public InventoryPage addToCart(String productName) {
        actions.click(addButton(productName));
        return this;
    }

    public InventoryPage removeFromCart(String productName) {
        actions.click(removeButton(productName));
        return this;
    }

    public ProductDetailsPage openProduct(String productName) {
        log.info("Opening product '{}'", productName);
        actions.click(titleLink(productName));
        return new ProductDetailsPage(driver);
    }

    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }

    // Name-based locators (see the data-test pattern), never the item's position.
    private static By addButton(String productName) {
        return By.cssSelector("[data-test='add-to-cart-" + Products.slug(productName) + "']");
    }

    private static By removeButton(String productName) {
        return By.cssSelector("[data-test='remove-" + Products.slug(productName) + "']");
    }

    private static By titleLink(String productName) {
        return By.cssSelector("[data-test$='-title-link'][aria-label='View details for " + productName + "']");
    }
}