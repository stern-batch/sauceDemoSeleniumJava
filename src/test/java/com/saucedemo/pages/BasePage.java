package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.saucedemo.utils.Config;
import com.saucedemo.utils.Expect;

/**
 * Shared plumbing for every page object. Playwright auto-waits on every action; in Selenium we do it here,
 * so page methods and tests never need sleeps.
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Expect expect;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.EXPECT_TIMEOUT);
        this.expect = Expect.that(driver);
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Clears the field and types the value, like Playwright's fill(). */
    protected void fill(By locator, String value) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(value);
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    public int count(By locator) {
        return driver.findElements(locator).size();
    }

    public boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }
}
