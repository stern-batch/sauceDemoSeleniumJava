package com.saucedemo.tests;

import java.util.regex.Pattern;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.TestData;
import com.saucedemo.data.TestData.Products;
import com.saucedemo.data.TestData.Users;
import com.saucedemo.pages.CheckoutInfoPage;
import com.saucedemo.pages.CheckoutInfoPage.CustomerInfo;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;

/** Negative paths (TC-13, TC-14, TC-15 and locked-out login). */
public class NegativeTest extends BaseTest {

    @Test(description = "locked-out user is blocked with a clear message and stays on login")
    public void lockedOutUserIsBlocked() {
        LoginPage login = loginPage();
        login.open();
        login.login(Users.LOCKED_OUT.username(), Users.LOCKED_OUT.password());

        expect().toHaveText(login.error, "Epic sadface: Sorry, this user has been locked out.");
        expect().toHaveUrl(Pattern.compile("saucedemo\\.com/$"));
        expect().toHaveCount(inventoryPage().inventoryList, 0);
    }

    @DataProvider(name = "missingFields", parallel = true)
    public Object[][] missingFields() {
        CustomerInfo c = TestData.CUSTOMER;
        return new Object[][] {
            { "First Name", new CustomerInfo(null, c.lastName(), c.postalCode()) },
            { "Last Name", new CustomerInfo(c.firstName(), null, c.postalCode()) },
            { "Postal Code", new CustomerInfo(c.firstName(), c.lastName(), null) },
        };
    }

    @Test(dataProvider = "missingFields", description = "checkout is blocked when a required field is missing")
    public void checkoutIsBlockedWhenFieldMissing(String missing, CustomerInfo info) {
        InventoryPage inventory = loggedIn();
        CheckoutInfoPage checkoutInfo = checkoutInfoPage();
        inventory.addToCart(Products.BACKPACK);
        checkoutInfo.open();

        checkoutInfo.submit(info);

        expect().toHaveText(checkoutInfo.error, "Error: " + missing + " is required");
        checkoutInfo.expectLoaded();
    }
}
