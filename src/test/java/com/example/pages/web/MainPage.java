package com.example.pages.web;

import com.example.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.util.Set;

public class MainPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By heading = By.tagName("h1");
    private final By articleLinks = By.cssSelector("article a[data-announcement-title]");
    private final By allNewsLink = By.cssSelector("a[href='/text/']");
    private final By footer = By.tagName("footer");
    private final By footerSubscriptionLink = By.cssSelector("footer a[href*='/subscription/']");

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigReader.getDuration("wait.web.seconds"));
    }

    public MainPage open() {
        driver.get(ConfigReader.getProperty("site.url"));
        return this;
    }

    public String getTitle() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(heading));
        return driver.getTitle();
    }

    public String getHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(heading)).getText();
    }

    public OpenedArticle openFirstArticle() {
        WebElement link = firstVisibleLink(articleLinks);
        String expectedTitle = link.getDomAttribute("data-announcement-title");
        String expectedPath = URI.create(link.getAttribute("href")).getPath();
        clickAndSwitchIfNeeded(link, expectedPath);
        return new OpenedArticle(new ArticlePage(driver), expectedTitle, expectedPath);
    }

    public NewsPage openAllNews() {
        WebElement link = firstVisibleLink(allNewsLink);
        clickAndSwitchIfNeeded(link, "/text/");
        return new NewsPage(driver);
    }

    public boolean isFooterDisplayed() {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(footer));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'start'});", element);
        return element.isDisplayed();
    }

    public boolean isFooterSubscriptionLinkDisplayed() {
        // Адаптивная верстка содержит несколько ссылок на подписку, часть из них скрыта.
        return firstVisibleLink(footerSubscriptionLink).isDisplayed();
    }

    private WebElement firstVisibleLink(By locator) {
        return wait.until(d -> d.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .filter(WebElement::isEnabled)
                .findFirst().orElse(null));
    }

    // Некоторые ссылки сайта могут открываться в новой вкладке.
    private void clickAndSwitchIfNeeded(WebElement link, String expectedPath) {
        Set<String> initialHandles = driver.getWindowHandles();
        link.click();
        wait.until(d -> {
            for (String handle : d.getWindowHandles()) {
                if (!initialHandles.contains(handle)) {
                    d.switchTo().window(handle);
                    break;
                }
            }
            return expectedPath.equals(URI.create(d.getCurrentUrl()).getPath());
        });
    }

    public record OpenedArticle(ArticlePage page, String expectedTitle, String expectedPath) {}
}
