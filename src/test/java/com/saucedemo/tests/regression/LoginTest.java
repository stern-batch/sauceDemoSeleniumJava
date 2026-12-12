package com.saucedemo.tests.regression;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.saucedemo.base.BaseTest;
import com.saucedemo.data.TestData.Users;
import com.saucedemo.pages.LoginPage;

/** TC-02 Login validation messages. */
public class LoginTest extends BaseTest {

    private static final String NO_MATCH = "Epic sadface: Username and password do not match any user in this service";

    @DataProvider(name = "invalidLogins", parallel = true)
    public Object[][] invalidLogins() {
        return new Object[][] {
            { "both fields empty", "", "", "Epic sadface: Username is required" },
            { "password empty", Users.STANDARD.username(), "", "Epic sadface: Password is required" },
            { "wrong password", Users.STANDARD.username(), "wrong_password", NO_MATCH },
            { "username in different case", "Standard_User", Users.STANDARD.password(), NO_MATCH },
        };
    }

    @Test(dataProvider = "invalidLogins", description = "TC-02 invalid login shows the right error and does not log in")
    public void tc02InvalidLoginShowsError(String caseName, String username, String password, String error) {
        LoginPage login = loginPage();
        login.open();
        login.login(username, password);

        expect().toHaveText(login.error, error);
        expect().toBeVisible(login.loginButton);
        expect().toHaveCount(inventoryPage().inventoryList, 0);
    }

    @Test(description = "TC-02 password field is masked")
    public void tc02PasswordFieldIsMasked() {
        LoginPage login = loginPage();
        login.open();
        expect().toHaveAttribute(login.password, "type", "password");
    }
}
