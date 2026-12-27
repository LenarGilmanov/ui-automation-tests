package com.example.pages.mobile;

import com.example.utils.ConfigReader;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WikiScreen {
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final By skipButton = AppiumBy.id("org.wikipedia:id/fragment_onboarding_skip_button");
    private final By searchContainer = AppiumBy.id("org.wikipedia:id/search_container");
    private final By searchHint = AppiumBy.accessibilityId("Search Wikipedia");

    public WikiScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigReader.getDuration("wait.mobile.seconds"));
    }

    public void prepareHomeScreen() {
        // В новой сессии встречается либо экран онбординга, либо готовая строка поиска.
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(skipButton),
                ExpectedConditions.visibilityOfElementLocated(searchHint)));
        for (WebElement button : driver.findElements(skipButton)) {
            if (button.isDisplayed() && button.isEnabled()) {
                button.click();
                break;
            }
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchHint));
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchContainer));
    }

    public boolean isSearchDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(searchHint)).isDisplayed();
    }

    public SearchScreen openSearch() {
        wait.until(ExpectedConditions.elementToBeClickable(searchContainer)).click();
        return new SearchScreen(driver);
    }
}
