package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {
    public final By title = testId("title");
    public final By header = testId("complete-header");
    public final By backHomeButton = testId("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public void expectOrderConfirmed() {
        expect.toHaveUrl(Pattern.compile("/checkout-complete\\.html$"));
        expect.toHaveText(title, "Checkout: Complete!");
        expect.toHaveText(header, "Thank you for your order!");
    }

    public void backHome() {
        click(backHomeButton);
    }
}
