package com.saucedemo.utils;

import java.util.Map;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Creates one browser per test (Playwright gives every test a fresh context, so we do the same).
 * Selenium Manager (built into Selenium 4.6+) downloads the matching driver, so no WebDriverManager is needed.
 */
public final class DriverFactory {
    private DriverFactory() {}

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    public static WebDriver start() {
        WebDriver driver = switch (Config.BROWSER) {
            case "firefox" -> new FirefoxDriver(firefoxOptions());
            case "chrome" -> new ChromeDriver(chromeOptions());
            default -> throw new IllegalArgumentException("Unknown browser '" + Config.BROWSER + "'. Use chrome or firefox.");
        };
        driver.manage().timeouts().pageLoadTimeout(Config.PAGE_LOAD_TIMEOUT);
        // No implicit wait: all waiting is explicit (WebDriverWait / Expect), mixing the two causes unpredictable delays.
        driver.manage().window().setSize(new Dimension(1280, 720));
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver get() {
        WebDriver d = DRIVER.get();
        if (d == null) throw new IllegalStateException("No browser started for this thread");
        return d;
    }

    public static void quit() {
        WebDriver d = DRIVER.get();
        if (d != null) {
            try {
                d.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    /**
     * Emulates a phone-sized viewport (Playwright's test.use({ viewport })).
     * Chrome uses DevTools device metrics, because a real desktop window cannot shrink below ~500px on Windows.
     */
    public static void setViewport(WebDriver driver, int width, int height) {
        if (driver instanceof ChromiumDriver chromium) {
            chromium.executeCdpCommand("Emulation.setDeviceMetricsOverride", Map.of(
                    "width", width, "height", height, "deviceScaleFactor", 1, "mobile", false));
        } else {
            driver.manage().window().setSize(new Dimension(width, height));
        }
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions o = new ChromeOptions();
        if (Config.HEADLESS) o.addArguments("--headless=new");
        o.addArguments("--window-size=1280,720", "--disable-search-engine-choice-screen", "--no-first-run");
        // Stops Chrome's "change your password" / leak-detection popups that appear after logging in with secret_sauce.
        o.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        if (Config.IS_CI) o.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        return o;
    }

    private static FirefoxOptions firefoxOptions() {
        FirefoxOptions o = new FirefoxOptions();
        if (Config.HEADLESS) o.addArguments("-headless");
        return o;
    }
}
