package com.example.tests.web;

import com.example.utils.ConfigReader;
import com.example.utils.TestArtifacts;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

public abstract class BaseWebTest {
    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000", "--lang=ru-RU");
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (Boolean.parseBoolean(ConfigReader.getProperty("browser.headless"))) {
            options.addArguments("--headless=new");
        }
        String binary = ConfigReader.getProperty("browser.binary");
        if (!binary.isBlank()) {
            options.setBinary(binary);
        }
        String proxy = ConfigReader.getProperty("browser.proxy");
        if (!proxy.isBlank()) {
            options.addArguments("--proxy-server=" + proxy);
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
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
