package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.buttonNamed;
import static com.saucedemo.utils.Locators.testId;
import static com.saucedemo.utils.Locators.xpathLiteral;

import java.util.List;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import com.saucedemo.utils.Money;

public class InventoryPage extends BasePage {
    public final HeaderComponent header;
    public final By title = testId("title");
    public final By items = testId("inventory-item");
    public final By itemNames = testId("inventory-item-name");
    public final By itemPrices = testId("inventory-item-price");
    public final By sortSelect = testId("product-sort-container");
    public final By inventoryList = testId("inventory-list");
    public final By removeButtons = By.xpath("//*[@data-test='inventory-item']//button[normalize-space()='Remove']");

    public enum Sort {
        AZ("az"), ZA("za"), LOHI("lohi"), HILO("hilo");
        final String value;
        Sort(String value) { this.value = value; }
    }

    public InventoryPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    public void expectLoaded() {
        expect.toHaveUrl(Pattern.compile("/inventory\\.html$"));
        expect.toHaveText(title, "Products");
    }

    public void sortBy(Sort option) {
        new Select(visible(sortSelect)).selectByValue(option.value);
    }

    public List<String> names() {
        return driver.findElements(itemNames).stream().map(e -> e.getText().trim()).toList();
    }

    public String firstName() {
        return text(itemNames);
    }

    public List<Integer> pricesInCents() {
        return driver.findElements(itemPrices).stream().map(e -> Money.toCents(e.getText())).toList();
    }

    /** Item card located by its visible product name, not by position or generated id. */
    public By item(String name) {
        return By.xpath("//*[@data-test='inventory-item'][.//*[@data-test='inventory-item-name' and normalize-space()="
                + xpathLiteral(name) + "]]");
    }

    private WebElement card(String name) {
        return visible(item(name));
    }

    public int priceInCents(String name) {
        return Money.toCents(card(name).findElement(testId("inventory-item-price")).getText());
    }

    public void openProduct(String name) {
        card(name).findElement(testId("inventory-item-name")).click();
        // The detail page reuses the list's data-test ids, so wait for it before anything queries them.
        expect.toHaveUrl(Pattern.compile("/inventory-item\\.html\\?id=\\d+$"));
        expect.toBeVisible(testId("back-to-products"));
    }

    public void addToCart(String name) {
        WebElement card = card(name);
        card.findElement(buttonNamed("Add to cart")).click();
        wait.until(d -> !card.findElements(buttonNamed("Remove")).isEmpty());
    }
}
