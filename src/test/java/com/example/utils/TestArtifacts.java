package com.example.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public final class TestArtifacts {
    private TestArtifacts() {}

    public static void captureFailure(WebDriver driver, ITestResult result) {
        if (result.isSuccess() || !(driver instanceof TakesScreenshot screenshotDriver)) {
            return;
        }
        try {
            Path directory = Path.of("target", "screenshots");
            Files.createDirectories(directory);
            String name = result.getTestClass().getRealClass().getSimpleName()
                    + "-" + result.getMethod().getMethodName()
                    + "-" + Instant.now().toEpochMilli() + ".png";
            Path screenshot = directory.resolve(name);
            Files.write(screenshot, screenshotDriver.getScreenshotAs(OutputType.BYTES));
            Reporter.log("Failure screenshot: " + screenshot.toAbsolutePath(), true);
        } catch (IOException | RuntimeException e) {
            // Сбой сохранения скриншота не должен скрывать исходную ошибку теста.
            Reporter.log("Could not capture screenshot: " + e.getMessage(), true);
        }
    }
}
