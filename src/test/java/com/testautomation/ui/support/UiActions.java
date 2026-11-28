package com.testautomation.ui.support;

import com.testautomation.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Wait-based helpers shared by pages and components (no Thread.sleep).
 * Built from a WebDriver; pages and components each HAVE one.
 */
public class UiActions {
    private static final Logger log = LoggerFactory.getLogger(UiActions.class);

    private final WebDriver driver;
    private final WebDriverWait wait;

    public UiActions(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.getExplicitWait());
    }

    public void click(By locator) {
        log.info("Clicking {}", locator);
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** The typed text is never logged (it can be a password). */
    public void type(By locator, String text) {
        log.info("Typing into {}", locator);
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }

    public String textOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    /**
     * Checks visibility NOW, without waiting.
     * For elements that may legitimately be absent (e.g. the cart badge):
     * waiting would cost the full timeout every time the answer is "no".
     */
    public boolean isVisible(By locator) {
        // Returns null (no exception) when the element is missing or hidden.
        return ExpectedConditions.visibilityOfElementLocated(locator).apply(driver) != null;
    }

    public void waitForUrlContains(String fragment) {
        log.info("Waiting for URL to contain '{}'", fragment);
        wait.until(ExpectedConditions.urlContains(fragment));
        log.info("Now on {}", driver.getCurrentUrl());
    }

    /** For page-specific conditions, e.g. waitUntil(ExpectedConditions.attributeToBe(...)). */
    public <T> T waitUntil(ExpectedCondition<T> condition) {
        return wait.until(condition);
    }
}