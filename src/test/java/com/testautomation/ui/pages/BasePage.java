package com.testautomation.ui.pages;

import com.testautomation.ui.support.UiActions;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Parent of every page: holds the driver and HAS a UiActions for the wait helpers.
 * No page-specific logic here.
 */
public abstract class BasePage {
    // getClass(): log lines show the real page name, e.g. InventoryPage.
    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final UiActions actions;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.actions = new UiActions(driver);
    }
}