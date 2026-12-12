package com.saucedemo.tests.regression;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.Test;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.TestData.Products;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.InventoryPage.Sort;
import com.saucedemo.pages.ProductDetailPage;
import com.saucedemo.utils.DriverFactory;

public class CatalogueTest extends BaseTest {

    // ---- TC-06 Products can be sorted by name and price ------------------------

    @Test(description = "TC-06 Name (A to Z)")
    public void tc06SortNameAToZ() {
        InventoryPage inventory = loggedIn();
        inventory.sortBy(Sort.AZ);
        List<String> names = inventory.names();
        assertEquals(names, names.stream().sorted().toList());
        assertEquals(names.get(0), Products.BACKPACK);
    }

    @Test(description = "TC-06 Name (Z to A)")
    public void tc06SortNameZToA() {
        InventoryPage inventory = loggedIn();
        inventory.sortBy(Sort.ZA);
        List<String> names = inventory.names();
        assertEquals(names, names.stream().sorted(Comparator.reverseOrder()).toList());
        assertEquals(names.get(0), Products.RED_T_SHIRT);
    }

    @Test(description = "TC-06 Price (low to high)")
    public void tc06SortPriceLowToHigh() {
        InventoryPage inventory = loggedIn();
        inventory.sortBy(Sort.LOHI);
        List<Integer> prices = inventory.pricesInCents();
        assertEquals(prices, prices.stream().sorted().toList());
        assertEquals(inventory.firstName(), Products.ONESIE);
        assertEquals((int) prices.get(0), 799);
    }

    @Test(description = "TC-06 Price (high to low)")
    public void tc06SortPriceHighToLow() {
        InventoryPage inventory = loggedIn();
        inventory.sortBy(Sort.HILO);
        List<Integer> prices = inventory.pricesInCents();
        assertEquals(prices, prices.stream().sorted(Comparator.reverseOrder()).toList());
        assertEquals(inventory.firstName(), Products.FLEECE_JACKET);
        assertEquals((int) prices.get(0), 4999);
    }

    // ---- TC-07 -------------------------------------------------------------------

    @Test(description = "TC-07 product price is the same on the list and the detail page")
    public void tc07PriceMatchesOnDetailPage() {
        InventoryPage inventory = loggedIn();
        ProductDetailPage detail = productDetailPage();
        int listPrice = inventory.priceInCents(Products.BACKPACK);

        inventory.openProduct(Products.BACKPACK);

        expect().toHaveText(detail.name, Products.BACKPACK);
        assertEquals(detail.priceInCents(), listPrice);
        assertEquals(listPrice, 2999);
    }

    // ---- TC-09 mobile layout -------------------------------------------------------

    @Test(description = "TC-09 Products page fits a 375px screen without horizontal scrolling")
    public void tc09MobileLayoutHasNoHorizontalScroll() {
        DriverFactory.setViewport(driver(), 375, 667);
        InventoryPage inventory = loggedIn();

        expect().toHaveCount(inventory.items, 6);
        @SuppressWarnings("unchecked")
        Map<String, Long> m = (Map<String, Long>) ((JavascriptExecutor) driver()).executeScript(
                "return { scrollWidth: document.documentElement.scrollWidth, viewportWidth: window.innerWidth };");
        long scrollWidth = m.get("scrollWidth");
        long viewportWidth = m.get("viewportWidth");
        assertTrue(scrollWidth <= viewportWidth,
                "scrollWidth " + scrollWidth + " should be <= viewport width " + viewportWidth);
    }
}
