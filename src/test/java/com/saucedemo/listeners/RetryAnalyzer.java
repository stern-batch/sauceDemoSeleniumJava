package com.saucedemo.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import com.saucedemo.utils.Config;

/** One retry on CI, none locally and never for the known-defect suite (same as the Playwright config). */
public class RetryAnalyzer implements IRetryAnalyzer {
    private static final int MAX = Config.IS_CI && !"defects".equals(Config.SUITE) ? 1 : 0;
    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        return attempts++ < MAX;
    }
}
