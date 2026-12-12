package com.saucedemo.listeners;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import com.saucedemo.utils.Config;
import com.saucedemo.utils.DriverFactory;

/**
 * Saves a screenshot and the page HTML when a test fails (Playwright's screenshot: 'only-on-failure').
 * TestNG calls onTestFailure before @AfterMethod, so the browser is still open here.
 */
public class FailureArtifactsListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver;
        try {
            driver = DriverFactory.get();
        } catch (IllegalStateException noBrowser) {
            return;
        }
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName()
                + paramSuffix(result.getParameters());
        Path dir = Path.of("target", "failure-artifacts-" + Config.SUITE);
        try {
            Files.createDirectories(dir);
            Path png = dir.resolve(name + ".png");
            Files.write(png, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            Files.writeString(dir.resolve(name + ".html"), driver.getPageSource(), StandardCharsets.UTF_8);
            Reporter.log("Failure screenshot: " + png.toAbsolutePath(), true);
        } catch (IOException | RuntimeException e) {
            Reporter.log("Could not save failure artifacts: " + e.getMessage(), true);
        }
    }

    private static String paramSuffix(Object[] params) {
        if (params == null || params.length == 0) return "";
        return "[" + String.valueOf(params[0]).replaceAll("[^A-Za-z0-9._-]+", "_") + "]";
    }
}
