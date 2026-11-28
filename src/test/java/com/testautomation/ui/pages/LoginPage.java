package com.testautomation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {
    private static final By USERNAME     = By.id("user-name");
    private static final By PASSWORD     = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    // Empty until an error is shown (the inner error element was not in the shared HTML).
    private static final By ERROR        = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
        actions.waitUntil(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON));
        log.info("Login page loaded");
    }

    public InventoryPage loginAs(String username, String password) {
        submit(username, password);
        return new InventoryPage(driver);
    }

    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return this;
    }

    public String errorMessage() {
        return actions.textOf(ERROR);
    }

    private void submit(String username, String password) {
        log.info("Logging in as {}", username);
        actions.type(USERNAME, username);
        actions.type(PASSWORD, password);
        actions.click(LOGIN_BUTTON);
    }
}