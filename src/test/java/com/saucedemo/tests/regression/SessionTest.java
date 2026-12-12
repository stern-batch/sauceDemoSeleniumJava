package com.saucedemo.tests.regression;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.utils.Config;

public class SessionTest extends BaseTest {

    @DataProvider(name = "protectedPages", parallel = true)
    public Object[][] protectedPages() {
        return new Object[][] {
            { "/inventory.html", "/inventory.html" },
            { "/cart.html", "/cart.html" },
            { "/checkout-step-one.html", "/checkout-step-one.html" },
            { "/checkout-step-two.html", "/checkout-step-two.html" },
            { "/inventory-item.html?id=4", "/inventory-item.html" },
        };
    }

    @Test(dataProvider = "protectedPages", description = "TC-03 protected page shows the login form instead of the page")
    public void tc03ProtectedPageRequiresLogin(String url, String path) {
        LoginPage login = loginPage();
        driver().get(Config.url(url));

        expect().toBeVisible(login.loginButton);
        expect().toHaveText(login.error, "Epic sadface: You can only access '" + path + "' when you are logged in.");
        expect().toHaveCount(inventoryPage().title, 0);
    }

    @Test(description = "TC-04 browser Back after logout does not show the Products page")
    public void tc04BackAfterLogoutDoesNotShowProducts() {
        InventoryPage inventory = loggedIn();
        LoginPage login = loginPage();
        inventory.header.logout();
        expect().toBeVisible(login.loginButton);

        driver().navigate().back();

        expect().toHaveText(login.error, "Epic sadface: You can only access '/inventory.html' when you are logged in.");
        expect().toHaveCount(inventory.inventoryList, 0);
    }
}
