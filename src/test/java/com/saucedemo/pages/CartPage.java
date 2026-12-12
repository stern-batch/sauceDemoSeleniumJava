package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import java.util.List;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {
    public final By title = testId("title");
    public final By lineItems = LineItems.ROWS;
    public final By checkoutButton = testId("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void expectLoaded() {
        expect.toHaveUrl(Pattern.compile("/cart\\.html$"));
        expect.toHaveText(title, "Your Cart");
    }

    public List<LineItem> readItems() {
        return LineItems.read(driver);
    }

    public boolean isCheckoutEnabled() {
        return visible(checkoutButton).isEnabled();
    }

    public void checkout() {
        click(checkoutButton);
    }
}
