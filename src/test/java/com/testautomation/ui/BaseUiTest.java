package com.testautomation.ui;

import com.testautomation.config.Config;
import com.testautomation.ui.driver.DriverFactory;
import com.testautomation.ui.pages.InventoryPage;
import com.testautomation.ui.pages.LoginPage;
import com.testautomation.utils.TestLoggingExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Parent of every UI test class.
 * One NEW browser per test method (JUnit creates a new test instance per method),
 * so tests never share cookies, localStorage or cart state, even when classes run in parallel.
 * @Tag and @ExtendWith are inherited by subclasses.
 */
@Tag("ui")
@ExtendWith({TestLoggingExtension.class, ScreenshotOnFailureExtension.class})
public abstract class BaseUiTest {
    private static final Logger log = LoggerFactory.getLogger(BaseUiTest.class);

    private WebDriver driver;

    @BeforeEach
    void startBrowser() {
        driver = DriverFactory.create();
        String url = Config.getUiBaseUrl();
        log.info("Navigating to {}", url);
        driver.get(url);
    }

    @AfterEach
    void quitBrowser() {
        if (driver != null) {
            log.info("Quitting browser");
            driver.quit();
            driver = null;
        }
    }

    protected WebDriver getDriver() {
        return driver;
    }

    /** Logs in with the Config UI credentials (standard user) and returns the inventory page. */
    protected InventoryPage loginAsStandardUser() {
        return new LoginPage(driver).loginAs(Config.getUiUsername(), Config.getUiPassword());
    }
}