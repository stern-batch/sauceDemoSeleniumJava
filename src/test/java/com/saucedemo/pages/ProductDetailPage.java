package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.saucedemo.utils.Config;
import com.saucedemo.utils.Money;

public class ProductDetailPage extends BasePage {
    public final HeaderComponent header;
    public final By name = testId("inventory-item-name");
    public final By price = testId("inventory-item-price");
    public final By addToCartButton = By.xpath("//button[normalize-space()='Add to cart']");
    public final By backButton = testId("back-to-products");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    public void open(Object id) {
        driver.get(Config.url("/inventory-item.html?id=" + id));
        expect.toBeVisible(backButton);
    }

    public int priceInCents() {
        return Money.toCents(text(price));
    }
}
