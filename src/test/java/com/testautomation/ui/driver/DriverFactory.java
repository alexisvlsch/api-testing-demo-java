package com.testautomation.ui.driver;

import com.testautomation.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Creates a NEW WebDriver on every call, based on Config (browser, headless).
 * Drivers are resolved by Selenium Manager.
 */
public final class DriverFactory {
    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);

    // Headless browsers start with a small default window: use a common desktop size.
    private static final int WIDTH = 1920;
    private static final int HEIGHT = 1080;

    private DriverFactory() {
    }

    public static WebDriver create() {
        String browser = Config.getBrowser();
        boolean headless = Config.isHeadless();
        log.info("Starting {} (headless={})", browser, headless);

        WebDriver driver = switch (browser) {
            case "chrome" -> new ChromeDriver(chromeOptions(headless));
            case "firefox" -> new FirefoxDriver(firefoxOptions(headless));
            case "edge" -> new EdgeDriver(edgeOptions(headless));
            default -> throw new IllegalStateException("Unsupported browser: " + browser);
        };

        if (!headless) {
            driver.manage().window().maximize();
        }
        // The session id tells parallel browsers apart in the logs.
        log.info("Started {} session {}", browser, ((RemoteWebDriver) driver).getSessionId());
        return driver;
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        // No password manager and no leak detection: otherwise the saucedemo password triggers
        // a "Change your password" popup after login that blocks clicks.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        if (headless) {
            options.addArguments("--headless=new", "--window-size=" + WIDTH + "," + HEIGHT);
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless", "--width=" + WIDTH, "--height=" + HEIGHT);
        }
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=" + WIDTH + "," + HEIGHT);
        }
        return options;
    }
}