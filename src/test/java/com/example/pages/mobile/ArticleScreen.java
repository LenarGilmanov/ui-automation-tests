package com.example.pages.mobile;

import com.example.utils.ConfigReader;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ArticleScreen {
    private final WebDriverWait wait;
    private final By articleWebView = AppiumBy.id("org.wikipedia:id/page_web_view");

    public ArticleScreen(AndroidDriver driver) {
        this.wait = new WebDriverWait(driver, ConfigReader.getDuration("wait.mobile.seconds"));
    }

    public boolean isArticleDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(articleWebView)).isDisplayed();
    }

    public String getTitle(String expectedTitle) {
        // Заголовок отрисовывается внутри WebView, а не в нативном TextView.
        // Проверяем только точное совпадение внутри области статьи.
        String literal = xpathLiteral(expectedTitle);
        String match = "[normalize-space(@text)=" + literal
                + " or normalize-space(@content-desc)=" + literal + "]";
        String webView = "//*[@resource-id='org.wikipedia:id/page_web_view']";
        By articleTitle = AppiumBy.xpath(webView + match + " | " + webView + "//*" + match);
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(articleTitle));
        String text = title.getText();
        return text.isBlank() ? title.getAttribute("content-desc") : text;
    }

    private String xpathLiteral(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }
        if (!text.contains("\"")) {
            return "\"" + text + "\"";
        }
        throw new IllegalArgumentException("Unsupported quote combination in title: " + text);
    }
}
