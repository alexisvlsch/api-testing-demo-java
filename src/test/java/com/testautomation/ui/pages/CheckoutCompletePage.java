package com.testautomation.ui.pages;

import com.testautomation.ui.components.HeaderComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** "Checkout: Complete!" page. */
public class CheckoutCompletePage extends BasePage {
    // Wait on complete-header: "Back Home" has the same id as the product details back button.
    private static final By COMPLETE_HEADER = By.cssSelector("[data-test='complete-header']");
    private static final By BACK_HOME       = By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
        actions.waitUntil(ExpectedConditions.visibilityOfElementLocated(COMPLETE_HEADER));
        log.info("Checkout complete page loaded");
    }

    public String completeHeaderText() {
        return actions.textOf(COMPLETE_HEADER);
    }

    public InventoryPage backHome() {
        actions.click(BACK_HOME);
        return new InventoryPage(driver);
    }

    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }
}
