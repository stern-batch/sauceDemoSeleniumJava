package com.saucedemo.utils;

import java.time.Duration;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.openqa.selenium.StaleElementReferenceException;

/**
 * Polls a value until it satisfies a condition or the timeout runs out, then returns the last value seen.
 * This is what gives Playwright's web-first assertions their auto-retry; Expect builds on it.
 */
public final class Eventually {
    private Eventually() {}

    private static final long POLL_MS = 100;

    public static <T> T value(Supplier<T> read, Predicate<T> ok, Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        T last = null;
        while (true) {
            try {
                last = read.get();
                if (ok.test(last)) return last;
            } catch (StaleElementReferenceException ignored) {
                // The page re-rendered between find and read; just read again.
            }
            if (System.nanoTime() > deadline) return last;
            try {
                Thread.sleep(POLL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return last;
            }
        }
    }
}
