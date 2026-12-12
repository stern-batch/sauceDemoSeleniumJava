package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.saucedemo.utils.Config;

public class CheckoutInfoPage extends BasePage {
    public final By title = testId("title");
    public final By firstName = testId("firstName");
    public final By lastName = testId("lastName");
    public final By postalCode = testId("postalCode");
    public final By continueButton = testId("continue");
    public final By error = testId("error");

    /** Null fields are left blank. */
    public record CustomerInfo(String firstName, String lastName, String postalCode) {}

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(Config.url("/checkout-step-one.html"));
        expectLoaded();
    }

    public void expectLoaded() {
        expect.toHaveUrl(Pattern.compile("/checkout-step-one\\.html$"));
        expect.toHaveText(title, "Checkout: Your Information");
    }

    public void submit(CustomerInfo info) {
        if (info.firstName() != null) fill(firstName, info.firstName());
        if (info.lastName() != null) fill(lastName, info.lastName());
        if (info.postalCode() != null) fill(postalCode, info.postalCode());
        click(continueButton);
    }
}
