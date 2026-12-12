package com.saucedemo.pages;

import static com.saucedemo.utils.Locators.testId;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.saucedemo.utils.Config;

public class LoginPage extends BasePage {
    public final By username = testId("username");
    public final By password = testId("password");
    public final By loginButton = testId("login-button");
    public final By error = testId("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(Config.url("/"));
        expect.toBeVisible(loginButton);
    }

    public void login(String user, String pass) {
        fill(username, user);
        fill(password, pass);
        click(loginButton);
    }
}
