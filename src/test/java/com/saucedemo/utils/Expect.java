package com.saucedemo.utils;

import java.util.Objects;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

/**
 * Auto-waiting UI assertions, the Selenium counterpart of Playwright's expect(locator).toHaveText(...) etc.
 * Each check polls for up to Config.EXPECT_TIMEOUT, then asserts on the last value it saw.
 * Pass a SoftAssert to get expect.soft(...) behaviour (failure recorded, test carries on).
 */
public final class Expect {
    private final WebDriver driver;
    private final SoftAssert soft;

    private Expect(WebDriver driver, SoftAssert soft) {
        this.driver = driver;
        this.soft = soft;
    }

    public static Expect that(WebDriver driver) {
        return new Expect(driver, null);
    }

    public static Expect soft(WebDriver driver, SoftAssert soft) {
        return new Expect(driver, soft);
    }

    // ---- element checks -------------------------------------------------------

    public void toHaveText(By locator, String expected) {
        toHaveText(locator, expected, null);
    }

    public void toHaveText(By locator, String expected, String message) {
        String actual = Eventually.value(() -> textOrNull(locator), t -> Objects.equals(t, expected), Config.EXPECT_TIMEOUT);
        equals(actual, expected, msg(message, "text of " + locator));
    }

    public void toHaveCount(By locator, int expected) {
        toHaveCount(locator, expected, null);
    }

    public void toHaveCount(By locator, int expected, String message) {
        int actual = Eventually.value(() -> driver.findElements(locator).size(), n -> n == expected, Config.EXPECT_TIMEOUT);
        equals(actual, expected, msg(message, "count of " + locator));
    }

    public void toBeVisible(By locator) {
        boolean visible = Eventually.value(() -> isVisible(locator), v -> v, Config.EXPECT_TIMEOUT);
        isTrue(visible, locator + " should be visible");
    }

    /** Hidden = not in the DOM, or present but not displayed (same meaning as Playwright's toBeHidden). */
    public void toBeHidden(By locator) {
        toBeHidden(locator, null);
    }

    public void toBeHidden(By locator, String message) {
        boolean visible = Eventually.value(() -> isVisible(locator), v -> !v, Config.EXPECT_TIMEOUT);
        isTrue(!visible, msg(message, locator + " should be hidden"));
    }

    public void toHaveAttribute(By locator, String name, String expected) {
        String actual = Eventually.value(() -> driver.findElement(locator).getDomAttribute(name),
                v -> Objects.equals(v, expected), Config.EXPECT_TIMEOUT);
        equals(actual, expected, "attribute '" + name + "' of " + locator);
    }

    // ---- page checks ----------------------------------------------------------

    /** URL must match the regex somewhere (like Playwright's toHaveURL(/regex/)). */
    public void toHaveUrl(Pattern regex) {
        toHaveUrl(regex, null);
    }

    public void toHaveUrl(Pattern regex, String message) {
        String url = Eventually.value(driver::getCurrentUrl, u -> regex.matcher(u).find(), Config.EXPECT_TIMEOUT);
        isTrue(regex.matcher(url).find(), msg(message, "URL '" + url + "' should match " + regex));
    }

    public void notToHaveUrl(Pattern regex, String message) {
        String url = Eventually.value(driver::getCurrentUrl, u -> !regex.matcher(u).find(), Config.EXPECT_TIMEOUT);
        isTrue(!regex.matcher(url).find(), msg(message, "URL '" + url + "' should not match " + regex));
    }

    // ---- internals ------------------------------------------------------------

    private String textOrNull(By locator) {
        var found = driver.findElements(locator);
        return found.isEmpty() ? null : found.get(0).getText().trim();
    }

    private boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    private void equals(Object actual, Object expected, String message) {
        if (soft != null) soft.assertEquals(actual, expected, message);
        else Assert.assertEquals(actual, expected, message);
    }

    private void isTrue(boolean condition, String message) {
        if (soft != null) soft.assertTrue(condition, message);
        else Assert.assertTrue(condition, message);
    }

    private static String msg(String custom, String fallback) {
        return custom != null ? custom : fallback;
    }
}
