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

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chromium.ChromiumOptions;

import java.time.Duration;

/**
 * Creates a NEW WebDriver on every call, based on Config (browser, headless).
 * Drivers are resolved by Selenium Manager.
 */
public final class DriverFactory {
    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);

    // Headless browsers start with a small default window: use a common desktop size.
    private static final int WIDTH = 1920;
    private static final int HEIGHT = 1080;
    // Far below Selenium's 180 s HTTP read timeout: a stuck page fails after 30 s with a WebDriver error.
    private static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);
    // Jenkins sets BUILD_NUMBER for every build; the Gradle test JVM inherits it.
    private static final boolean ON_JENKINS = System.getenv("BUILD_NUMBER") != null;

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
        applyChromiumDefaults(options);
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
        applyChromiumDefaults(options);
        return options;
    }

    private static void applyChromiumDefaults(ChromiumOptions<?> options) {
        // Return at DOMContentLoaded; page objects wait explicitly for the elements they use.
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.setPageLoadTimeout(PAGE_LOAD_TIMEOUT);
        if (ON_JENKINS) {
            // Jenkins service = LocalSystem in Session 0: no GPU, renderer sandbox unreliable there.
            options.addArguments("--no-sandbox", "--disable-gpu");
        }
    }
}