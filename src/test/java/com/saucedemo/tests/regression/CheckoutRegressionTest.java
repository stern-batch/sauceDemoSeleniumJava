package com.saucedemo.tests.regression;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Test;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.TestData;
import com.saucedemo.data.TestData.Products;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutOverviewPage;
import com.saucedemo.pages.CheckoutOverviewPage.Summary;
import com.saucedemo.pages.InventoryPage;

public class CheckoutRegressionTest extends BaseTest {

    @Test(description = "TC-12 totals are correct for three products")
    public void tc12TotalsForThreeProducts() {
        InventoryPage inventory = loggedIn();
        CartPage cart = cartPage();
        CheckoutOverviewPage overview = checkoutOverviewPage();

        for (String name : new String[] { Products.BACKPACK, Products.BOLT_T_SHIRT, Products.FLEECE_JACKET }) {
            inventory.addToCart(name);
        }
        inventory.header.openCart();
        cart.expectLoaded();
        cart.checkout();
        checkoutInfoPage().submit(TestData.CUSTOMER);
        overview.expectLoaded();
        expect().toHaveCount(overview.lineItems, 3);

        Summary s = overview.readSummary();
        assertEquals(s.subtotalCents(), 9597, "item total $95.97");
        assertEquals(s.taxCents(), 768, "tax $7.68");
        assertEquals(s.totalCents(), 10365, "total $103.65");
    }
}
