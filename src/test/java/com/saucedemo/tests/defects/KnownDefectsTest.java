package com.saucedemo.tests.defects;

import java.util.regex.Pattern;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.TestData;
import com.saucedemo.data.TestData.Products;
import com.saucedemo.data.TestData.Users;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutInfoPage;
import com.saucedemo.pages.CheckoutInfoPage.CustomerInfo;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.ProductDetailPage;
import com.saucedemo.utils.Config;
import com.saucedemo.utils.Expect;

/**
 * Each test asserts the CORRECT behaviour, so it fails (red) while the defect exists and passes once it is fixed.
 * Run separately with `mvn test -Dsuite=defects`; the default `mvn test` never includes this class.
 */
public class KnownDefectsTest extends BaseTest {

    @Test(description = "[D1] TC-18 an order cannot be placed with an empty cart")
    public void d1OrderCannotBePlacedWithEmptyCart() {
        InventoryPage inventory = loggedIn();
        CartPage cart = cartPage();
        inventory.header.openCart();
        cart.expectLoaded();
        expect().toHaveCount(cart.lineItems, 0);

        if (cart.isCheckoutEnabled()) cart.checkout();

        expect().notToHaveUrl(Pattern.compile("checkout-step-one\\.html"), "checkout must not start with an empty cart");
    }

    @Test(description = "[D2] TC-16 checkout rejects customer details that contain only spaces")
    public void d2SpacesOnlyDetailsAreRejected() {
        InventoryPage inventory = loggedIn();
        CheckoutInfoPage info = checkoutInfoPage();
        inventory.addToCart(Products.BACKPACK);
        info.open();

        info.submit(new CustomerInfo("   ", "   ", "   "));

        expect().toHaveText(info.error, "Error: First Name is required", "spaces-only must be treated as empty");
        info.expectLoaded();
    }

    @Test(description = "[D2] TC-17 customer information step cannot be skipped by URL")
    public void d2InformationStepCannotBeSkipped() {
        InventoryPage inventory = loggedIn();
        inventory.addToCart(Products.BACKPACK);

        driver().get(Config.url("/checkout-step-two.html"));

        expect().toHaveUrl(Pattern.compile("checkout-step-one\\.html$"), "user must be sent back to Your Information");
    }

    @Test(description = "[D3] TC-05 cart is not carried over to a different user after logout")
    public void d3CartNotCarriedToAnotherUser() {
        InventoryPage inventory = loggedIn();
        CartPage cart = cartPage();
        SoftAssert soft = new SoftAssert();
        Expect softly = Expect.soft(driver(), soft);

        inventory.addToCart(Products.FLEECE_JACKET);
        inventory.header.logout();

        loginPage().login(Users.VISUAL.username(), Users.VISUAL.password());
        inventory.expectLoaded();

        softly.toBeHidden(inventory.header.cartBadge, "second user must not see a cart badge");
        inventory.header.openCart();
        cart.expectLoaded();
        softly.toHaveCount(cart.lineItems, 0, "second user's cart must be empty");
        soft.assertAll();
    }

    @Test(description = "[D4] TC-10 Reset App State clears the cart and resets all product buttons")
    public void d4ResetAppStateClearsEverything() {
        InventoryPage inventory = loggedIn();
        SoftAssert soft = new SoftAssert();
        Expect softly = Expect.soft(driver(), soft);

        inventory.addToCart(Products.BACKPACK);
        inventory.addToCart(Products.BIKE_LIGHT);

        inventory.header.resetAppState();

        softly.toBeHidden(inventory.header.cartBadge, "cart badge is cleared");
        softly.toHaveCount(inventory.removeButtons, 0, "no product may still show \"Remove\"");
        soft.assertAll();
    }

    @Test(description = "[D5] TC-08 a non-existent product cannot be added to the cart")
    public void d5NonExistentProductCannotBeAdded() {
        InventoryPage inventory = loggedIn();
        ProductDetailPage detail = productDetailPage();
        CartPage cart = cartPage();
        SoftAssert soft = new SoftAssert();
        Expect softly = Expect.soft(driver(), soft);

        detail.open(999);

        softly.toHaveCount(detail.addToCartButton, 0, "invalid product must not be purchasable");
        if (detail.isPresent(detail.addToCartButton)) driver().findElement(detail.addToCartButton).click();

        inventory.header.openCart();
        cart.expectLoaded();
        int badge = cart.isPresent(inventory.header.cartBadge)
                ? Integer.parseInt(driver().findElement(inventory.header.cartBadge).getText().trim())
                : 0;
        soft.assertEquals(badge, cart.count(cart.lineItems), "badge count must match the items listed in the cart");

        cart.checkout();
        checkoutInfoPage().submit(TestData.CUSTOMER);
        softly.toHaveText(checkoutOverviewPage().title, "Checkout: Overview", "checkout overview must render");
        soft.assertAll();
    }
}
