package com.saucedemo.data;

import com.saucedemo.pages.CheckoutInfoPage.CustomerInfo;
import com.saucedemo.utils.Config;

public final class TestData {
    private TestData() {}

    public record User(String username, String password) {}

    public static final class Users {
        public static final User STANDARD = new User("standard_user", Config.PASSWORD);
        public static final User LOCKED_OUT = new User("locked_out_user", Config.PASSWORD);
        public static final User VISUAL = new User("visual_user", Config.PASSWORD);
    }

    public static final class Products {
        public static final String BACKPACK = "Sauce Labs Backpack";
        public static final String BIKE_LIGHT = "Sauce Labs Bike Light";
        public static final String BOLT_T_SHIRT = "Sauce Labs Bolt T-Shirt";
        public static final String FLEECE_JACKET = "Sauce Labs Fleece Jacket";
        public static final String ONESIE = "Sauce Labs Onesie";
        public static final String RED_T_SHIRT = "Test.allTheThings() T-Shirt (Red)";
    }

    public static final CustomerInfo CUSTOMER = new CustomerInfo("Ada", "Lovelace", "560001");

    /** Business rule observed on the site; if it changes, this suite should fail loudly. */
    public static final double TAX_RATE = 0.08;
}
