package com.saucedemo.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.saucedemo.data.TestData.Users;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutCompletePage;
import com.saucedemo.pages.CheckoutInfoPage;
import com.saucedemo.pages.CheckoutOverviewPage;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductDetailPage;
import com.saucedemo.utils.DriverFactory;
import com.saucedemo.utils.Expect;

/**
 * Plays the role of Playwright's fixtures.js: a fresh browser per test, page objects on demand,
 * and loggedIn() for tests that start on the Products page.
 *
 * Page objects are created per call from the current thread's driver (not stored in fields),
 * so tests stay safe when TestNG runs methods of the same class in parallel.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverFactory.start();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverFactory.quit();
    }

    protected WebDriver driver() { return DriverFactory.get(); }

    protected Expect expect() { return Expect.that(driver()); }

    protected LoginPage loginPage() { return new LoginPage(driver()); }
    protected InventoryPage inventoryPage() { return new InventoryPage(driver()); }
    protected CartPage cartPage() { return new CartPage(driver()); }
    protected CheckoutInfoPage checkoutInfoPage() { return new CheckoutInfoPage(driver()); }
    protected CheckoutOverviewPage checkoutOverviewPage() { return new CheckoutOverviewPage(driver()); }
    protected CheckoutCompletePage checkoutCompletePage() { return new CheckoutCompletePage(driver()); }
    protected ProductDetailPage productDetailPage() { return new ProductDetailPage(driver()); }

    /** Logs in as standard_user through the UI and lands on the inventory page. */
    protected InventoryPage loggedIn() {
        LoginPage login = loginPage();
        login.open();
        login.login(Users.STANDARD.username(), Users.STANDARD.password());
        InventoryPage inventory = inventoryPage();
        inventory.expectLoaded();
        return inventory;
    }

    /** Labels a block in the report, like Playwright's test.step(). */
    protected void step(String name, Runnable body) {
        org.testng.Reporter.log("STEP: " + name, true);
        try {
            body.run();
        } catch (AssertionError e) {
            AssertionError wrapped = new AssertionError("[step: " + name + "] " + e.getMessage(), e);
            wrapped.setStackTrace(e.getStackTrace());
            throw wrapped;
        }
    }
}
