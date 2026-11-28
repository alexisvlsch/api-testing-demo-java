package com.testautomation.ui.pages;

import com.testautomation.ui.support.Products;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Checkout step two: "Checkout: Overview". */
public class CheckoutOverviewPage extends BasePage {
    private static final By SUMMARY_CONTAINER = By.cssSelector("[data-test='checkout-summary-container']");
    private static final By ITEM_NAMES        = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ITEM_TOTAL        = By.cssSelector("[data-test='subtotal-label']");
    private static final By TAX               = By.cssSelector("[data-test='tax-label']");
    private static final By TOTAL             = By.cssSelector("[data-test='total-label']");
    private static final By FINISH            = By.id("finish");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
        actions.waitUntil(ExpectedConditions.visibilityOfElementLocated(SUMMARY_CONTAINER));
        log.info("Checkout overview page loaded");
    }

    public List<String> itemNames() {
        return actions.textsOf(ITEM_NAMES);
    }

    /** "Item total: $29.99" -> 29.99 */
    public double itemTotal() {
        return amountOf(actions.textOf(ITEM_TOTAL));
    }

    /** "Tax: $2.40" -> 2.40 */
    public double tax() {
        return amountOf(actions.textOf(TAX));
    }

    /** "Total: $32.39" -> 32.39 */
    public double total() {
        return amountOf(actions.textOf(TOTAL));
    }

    public CheckoutCompletePage finish() {
        actions.click(FINISH);
        return new CheckoutCompletePage(driver);
    }

    // Keeps the part from "$" on, then reuses the shared price parser.
    private static double amountOf(String labelText) {
        return Products.parsePrice(labelText.substring(labelText.indexOf('$')));
    }
}
