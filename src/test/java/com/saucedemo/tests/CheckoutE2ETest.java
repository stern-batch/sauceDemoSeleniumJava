package com.saucedemo.tests;

import static org.testng.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.testng.annotations.Test;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.TestData;
import com.saucedemo.data.TestData.Products;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutCompletePage;
import com.saucedemo.pages.CheckoutInfoPage;
import com.saucedemo.pages.CheckoutOverviewPage;
import com.saucedemo.pages.CheckoutOverviewPage.Summary;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LineItem;

/** Purchase journey – standard_user (TC-01, TC-11). */
public class CheckoutE2ETest extends BaseTest {

    @Test(groups = "smoke", description = "user can buy two products and totals are calculated correctly")
    public void userCanBuyTwoProductsAndTotalsAreCorrect() {
        InventoryPage inventory = loggedIn();
        CartPage cart = cartPage();
        CheckoutInfoPage info = checkoutInfoPage();
        CheckoutOverviewPage overview = checkoutOverviewPage();
        CheckoutCompletePage complete = checkoutCompletePage();

        List<String> chosen = List.of(Products.BACKPACK, Products.FLEECE_JACKET);
        List<LineItem> expectedItems = new ArrayList<>();
        for (String name : chosen) {
            expectedItems.add(new LineItem(name, inventory.priceInCents(name), 1));
            inventory.addToCart(name);
        }
        expect().toHaveText(inventory.header.cartBadge, String.valueOf(chosen.size()));

        step("cart shows exactly the selected products at catalogue prices", () -> {
            inventory.header.openCart();
            cart.expectLoaded();
            expect().toHaveCount(cart.lineItems, chosen.size());
            assertEquals(cart.readItems(), expectedItems);
        });

        step("customer information is accepted", () -> {
            cart.checkout();
            info.expectLoaded();
            info.submit(TestData.CUSTOMER);
        });

        step("overview lists the same items and totals are consistent", () -> {
            overview.expectLoaded();
            expect().toHaveCount(overview.lineItems, chosen.size());
            assertEquals(overview.readItems(), expectedItems);

            Summary s = overview.readSummary();
            int expectedSubtotal = expectedItems.stream().mapToInt(i -> i.priceCents() * i.quantity()).sum();
            assertEquals(s.subtotalCents(), expectedSubtotal, "item total = sum of line prices");
            assertEquals(s.taxCents(), (int) Math.round(expectedSubtotal * TestData.TAX_RATE),
                    "tax = " + (int) (TestData.TAX_RATE * 100) + "% of item total");
            assertEquals(s.totalCents(), s.subtotalCents() + s.taxCents(), "total = item total + tax");
        });

        step("order is confirmed and the cart is emptied", () -> {
            overview.finish();
            complete.expectOrderConfirmed();
            expect().toBeHidden(inventory.header.cartBadge);

            complete.backHome();
            inventory.expectLoaded();
            expect().toHaveCount(inventory.removeButtons, 0);
            inventory.header.openCart();
            expect().toHaveCount(cart.lineItems, 0);
        });
    }
}
