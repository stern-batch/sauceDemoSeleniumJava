package com.saucedemo.utils;

import org.openqa.selenium.By;

public final class Locators {
    private Locators() {}

    /** Selenium version of page.getByTestId(id) with testIdAttribute: 'data-test'. */
    public static By testId(String id) {
        return By.cssSelector("[data-test='" + id + "']");
    }

    /** A button whose visible text is exactly {@code text} (like getByRole('button', { name })). */
    public static By buttonNamed(String text) {
        return By.xpath(".//button[normalize-space()=" + xpathLiteral(text) + "]");
    }

    /** Quotes any string safely for XPath, including ones that contain both ' and ". */
    public static String xpathLiteral(String s) {
        if (!s.contains("'")) return "'" + s + "'";
        if (!s.contains("\"")) return "\"" + s + "\"";
        return "concat('" + s.replace("'", "', \"'\", '") + "')";
    }
}
