package com.saucedemo.utils;

import java.time.Duration;

/**
 * Run settings, read from -D system properties first and environment variables second
 * (same knobs as the Playwright config: BASE_URL, SAUCE_PASSWORD, browser, headless, CI).
 */
public final class Config {
    private Config() {}

    public static final String BASE_URL = stripTrailingSlash(get("baseUrl", "BASE_URL", "https://www.saucedemo.com"));
    public static final String PASSWORD = get("password", "SAUCE_PASSWORD", "secret_sauce");
    /** chrome (default) or firefox. */
    public static final String BROWSER = get("browser", "BROWSER", "chrome").toLowerCase();
    public static final boolean HEADLESS = Boolean.parseBoolean(get("headless", "HEADLESS", "true"));
    public static final boolean IS_CI = System.getenv("CI") != null;
    public static final String SUITE = get("suite", "SUITE", "core");

    /** Equivalent of Playwright's expect timeout. */
    public static final Duration EXPECT_TIMEOUT = Duration.ofSeconds(5);
    /** Page loads and navigation. */
    public static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(30);

    public static String url(String path) {
        return BASE_URL + (path.startsWith("/") ? path : "/" + path);
    }

    private static String get(String prop, String env, String fallback) {
        String v = System.getProperty(prop);
        if (v == null || v.isBlank()) v = System.getenv(env);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    private static String stripTrailingSlash(String s) {
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }
}
