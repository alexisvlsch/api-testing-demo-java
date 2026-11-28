package com.testautomation.ui;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.util.Optional;

/**
 * Attaches a PNG screenshot to the Allure result when a UI test fails.
 * Runs in afterTestExecution, i.e. BEFORE @AfterEach quits the browser.
 */
public class ScreenshotOnFailureExtension implements AfterTestExecutionCallback {
    private static final Logger log = LoggerFactory.getLogger(ScreenshotOnFailureExtension.class);

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Optional<Throwable> error = context.getExecutionException();
        // No failure, or a skipped test (failed assumption): nothing to do.
        if (error.isEmpty() || error.get() instanceof TestAbortedException) {
            return;
        }
        if (!(context.getRequiredTestInstance() instanceof BaseUiTest test)) {
            return;
        }
        WebDriver driver = test.getDriver();
        if (driver == null) {
            return;
        }
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), ".png");
            log.info("Screenshot attached for {}", context.getDisplayName());
        } catch (WebDriverException e) {
            // A broken browser must not hide the real test failure.
            log.warn("Could not take screenshot for {}", context.getDisplayName(), e);
        }
    }
}