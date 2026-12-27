package com.example.pages.web;

import com.example.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;

public class NewsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By articleLinks = By.cssSelector("main a[data-announcement-title], article a[data-announcement-title]");

    public NewsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigReader.getDuration("wait.web.seconds"));
    }

    public String getPath() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public String getHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1"))).getText();
    }

    public int getVisibleArticleCount() {
        return wait.until(d -> {
            int count = (int) d.findElements(articleLinks).stream().filter(WebElement::isDisplayed).count();
            return count > 0 ? count : null;
        });
    }
}
