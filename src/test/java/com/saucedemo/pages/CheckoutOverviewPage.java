package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import java.util.List;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.saucedemo.utils.Money;

public class CheckoutOverviewPage extends BasePage {
    public final By title = testId("title");
    public final By lineItems = LineItems.ROWS;
    public final By subtotal = testId("subtotal-label");
    public final By tax = testId("tax-label");
    public final By total = testId("total-label");
    public final By finishButton = testId("finish");

    public record Summary(int subtotalCents, int taxCents, int totalCents) {}

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public void expectLoaded() {
        expect.toHaveUrl(Pattern.compile("/checkout-step-two\\.html$"));
        expect.toHaveText(title, "Checkout: Overview");
    }

    public List<LineItem> readItems() {
        return LineItems.read(driver);
    }

    public Summary readSummary() {
        return new Summary(Money.toCents(text(subtotal)), Money.toCents(text(tax)), Money.toCents(text(total)));
    }

    public void finish() {
        click(finishButton);
    }
}
