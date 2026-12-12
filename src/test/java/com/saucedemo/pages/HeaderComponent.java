package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HeaderComponent extends BasePage {
    public final By cartLink = testId("shopping-cart-link");
    public final By cartBadge = testId("shopping-cart-badge");
    public final By openMenuButton = By.id("react-burger-menu-btn");
    public final By closeMenuButton = By.id("react-burger-cross-btn");
    public final By logoutLink = testId("logout-sidebar-link");
    public final By resetAppStateLink = testId("reset-sidebar-link");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public void openCart() {
        click(cartLink);
    }

    public void logout() {
        click(openMenuButton);
        click(logoutLink); // elementToBeClickable waits out the menu's slide-in animation
    }

    public void resetAppState() {
        click(openMenuButton);
        click(resetAppStateLink);
        click(closeMenuButton);
        expect.toBeHidden(resetAppStateLink);
    }
}
