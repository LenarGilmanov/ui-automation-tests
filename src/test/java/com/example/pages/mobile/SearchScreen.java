package com.example.pages.mobile;

import com.example.utils.ConfigReader;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class SearchScreen {
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final By searchInput = AppiumBy.id("org.wikipedia:id/search_src_text");
    private final By resultTitle = AppiumBy.id("org.wikipedia:id/page_list_item_title");

    public SearchScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigReader.getDuration("wait.mobile.seconds"));
    }

    public void searchFor(String query) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.clear();
        input.sendKeys(query);
    }

    public List<String> getResultTitles() {
        return wait.until(d -> {
            List<String> titles = d.findElements(resultTitle).stream()
                    .filter(WebElement::isDisplayed)
                    .map(WebElement::getText)
                    .filter(title -> !title.isBlank())
                    .toList();
            return titles.isEmpty() ? null : titles;
        });
    }

    private WebElement findExpectedResult(String expectedTitle) {
        return wait.until(d -> d.findElements(resultTitle).stream()
                .filter(WebElement::isDisplayed)
                .filter(element -> expectedTitle.equals(element.getText()))
                .findFirst().orElse(null));
    }

    public boolean hasResult(String expectedTitle) {
        return findExpectedResult(expectedTitle).isDisplayed();
    }

    public ArticleScreen openArticle(String expectedTitle) {
        findExpectedResult(expectedTitle).click();
        return new ArticleScreen(driver);
    }
}
