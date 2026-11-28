package com.testautomation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Checkout step one: "Checkout: Your Information". */
public class CheckoutInformationPage extends BasePage {
    private static final By INFO_CONTAINER = By.cssSelector("[data-test='checkout-info-container']");
    private static final By FIRST_NAME     = By.id("first-name");
    private static final By LAST_NAME      = By.id("last-name");
    private static final By POSTAL_CODE    = By.id("postal-code");
    private static final By CONTINUE       = By.id("continue");
    private static final By CANCEL         = By.id("cancel");
    private static final By ERROR          = By.cssSelector("[data-test='error']");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
        actions.waitUntil(ExpectedConditions.visibilityOfElementLocated(INFO_CONTAINER));
        log.info("Checkout information page loaded");
    }

    /** Pass "" to leave a field empty. */
    public CheckoutInformationPage fillInformation(String firstName, String lastName, String postalCode) {
        actions.type(FIRST_NAME, firstName);
        actions.type(LAST_NAME, lastName);
        actions.type(POSTAL_CODE, postalCode);
        return this;
    }

    public CheckoutOverviewPage continueToOverview() {
        actions.click(CONTINUE);
        return new CheckoutOverviewPage(driver);
    }

    public CheckoutInformationPage continueExpectingError() {
        actions.click(CONTINUE);
        return this;
    }

    public String errorMessage() {
        return actions.textOf(ERROR);
    }

    public CartPage cancel() {
        actions.click(CANCEL);
        return new CartPage(driver);
    }
}
