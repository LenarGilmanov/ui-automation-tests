package com.example.tests.mobile;

import com.example.utils.ConfigReader;
import com.example.utils.TestArtifacts;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

public abstract class BaseMobileTest {
    protected AndroidDriver driver;

    @BeforeMethod
    public void setUp() throws IOException {
        Path apk = Path.of(ConfigReader.getProperty("app.path")).toAbsolutePath().normalize();
        if (!Files.isRegularFile(apk) || Files.size(apk) == 0) {
            throw new IllegalStateException("Wikipedia APK is missing or empty: " + apk
                    + ". Run scripts/download-wikipedia.ps1 (see README).");
        }
        try (ZipFile file = new ZipFile(apk.toFile())) {
            if (file.getEntry("AndroidManifest.xml") == null) {
                throw new IllegalArgumentException("File is not an Android APK: " + apk);
            }
        }

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(ConfigReader.getProperty("platform.name"))
                .setAutomationName(ConfigReader.getProperty("automation.name"))
                .setDeviceName(ConfigReader.getProperty("device.name"))
                .setApp(apk.toString())
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAppWaitActivity("org.wikipedia.*")
                .setLanguage(ConfigReader.getProperty("app.language"))
                .setLocale(ConfigReader.getProperty("app.locale"))
                .setAutoGrantPermissions(true)
                .setNoReset(false);
        String udid = ConfigReader.getProperty("device.udid");
        if (!udid.isBlank()) {
            options.setUdid(udid);
        }

        driver = new AndroidDriver(URI.create(ConfigReader.getProperty("appium.server.url")).toURL(), options);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            try {
                TestArtifacts.captureFailure(driver, result);
            } finally {
                try {
                    driver.quit();
                } finally {
                    driver = null;
                }
            }
        }
    }
}
