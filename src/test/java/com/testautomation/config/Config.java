package com.testautomation.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/**
 * Central test configuration.
 *
 * Files (src/test/resources):
 *  - config.properties        : active environment (env=dev by default)
 *  - env/<env>.properties     : API settings for that environment (baseUri, timeouts, API test user)
 *  - ui.properties            : UI settings (saucedemo URL, browser, headless, explicit wait)
 *
 * Precedence: -D system property > file value.
 */
public class Config {
    private static final Properties ROOT = new Properties();
    private static final Properties ENV = new Properties();
    private static final Properties UI = new Properties();
    private static String activeEnv;

    private static final List<String> SUPPORTED_BROWSERS = List.of("chrome", "firefox", "edge");

    static {
        try {
            try (InputStream is = resource("/config.properties")) {
                if (is != null) ROOT.load(is);
            }
            activeEnv = System.getProperty("env", ROOT.getProperty("env", "dev")).trim();
            String envPath = "/env/" + activeEnv + ".properties";
            try (InputStream is = resource(envPath)) {
                if (is != null) ENV.load(is);
                else throw new IllegalStateException("Missing properties for env: " + envPath);
            }
            try (InputStream is = resource("/ui.properties")) {
                if (is != null) UI.load(is);
                else throw new IllegalStateException("Missing UI properties: /ui.properties");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    private static InputStream resource(String path) {
        return Config.class.getResourceAsStream(path);
    }

    // ---------- Existing API getters (unchanged) ----------

    public static String env() { return activeEnv; }
    public static String baseUri() { return System.getProperty("baseUri", mustGet(ENV, "baseUri")); }
    public static int connectTimeoutMs() { return Integer.parseInt(ENV.getProperty("connectTimeoutMs", "5000")); }
    public static int readTimeoutMs() { return Integer.parseInt(ENV.getProperty("readTimeoutMs", "10000")); }

    // ---------- API test user ----------

    public static String getApiUsername() { return mustGet(ENV, "api.username"); }
    public static String getApiPassword() { return mustGet(ENV, "api.password"); }

    // ---------- UI getters ----------

    public static String getUiBaseUrl() {
        return mustGet(UI, "ui.baseUrl");
    }
    public static String getUiUsername() { return mustGet(UI, "ui.username"); }
    public static String getUiPassword() { return mustGet(UI, "ui.password"); }

    /** chrome | firefox | edge. Override: -Dbrowser=firefox */
    public static String getBrowser() {
        String browser = override("browser", mustGet(UI, "ui.browser")).trim().toLowerCase();
        if (!SUPPORTED_BROWSERS.contains(browser)) {
            throw new IllegalStateException(
                    "Unsupported browser '" + browser + "'. Use one of " + SUPPORTED_BROWSERS);
        }
        return browser;
    }

    /** Override: -Dheadless=true */
    public static boolean isHeadless() {
        String value = override("headless", mustGet(UI, "ui.headless")).trim().toLowerCase();
        if (!value.equals("true") && !value.equals("false")) {
            throw new IllegalStateException("headless must be true or false, got '" + value + "'");
        }
        return Boolean.parseBoolean(value);
    }

    public static Duration getExplicitWait() {
        return Duration.ofSeconds(Long.parseLong(mustGet(UI, "ui.explicitWaitSeconds").trim()));
    }

    // ---------- Helpers ----------

    /** Returns the -D value when set and not blank, otherwise the file value. */
    private static String override(String systemPropertyName, String fileValue) {
        String v = System.getProperty(systemPropertyName);
        return (v != null && !v.isBlank()) ? v : fileValue;
    }

    private static String mustGet(Properties p, String key) {
        String v = p.getProperty(key);
        return Objects.requireNonNull(v, () -> "Missing config key: " + key);
    }

    public static String get(String key) {
        // Explicit -D overrides take precedence over file-based defaults.
        String v = System.getProperty(key);
        if (v != null) return v;
        v = ENV.getProperty(key);
        if (v != null) return v;
        v = UI.getProperty(key);
        if (v != null) return v;
        return ROOT.getProperty(key);
    }
}