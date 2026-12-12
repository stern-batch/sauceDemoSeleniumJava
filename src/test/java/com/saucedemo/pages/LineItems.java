package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.saucedemo.utils.Money;

/** Cart and checkout overview render line items with the same markup, so both pages share this reader. */
final class LineItems {
    private LineItems() {}

    static final By ROWS = testId("inventory-item");

    static List<LineItem> read(WebDriver driver) {
        List<LineItem> result = new ArrayList<>();
        for (WebElement row : driver.findElements(ROWS)) {
            result.add(new LineItem(
                    row.findElement(testId("inventory-item-name")).getText().trim(),
                    Money.toCents(row.findElement(testId("inventory-item-price")).getText()),
                    Integer.parseInt(row.findElement(testId("item-quantity")).getText().trim())));
        }
        return result;
    }
}
