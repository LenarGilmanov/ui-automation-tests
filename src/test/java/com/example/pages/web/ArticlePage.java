package com.example.pages.web;

import com.example.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;

public class ArticlePage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By title = By.id("article-title");

    public ArticlePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigReader.getDuration("wait.web.seconds"));
    }

    public String getTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(title)).getText();
    }

    public String getPath() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }
}
