package com.example.pages.web;

import com.example.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.util.List;
import java.util.Locale;

public class SearchResultsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By searchInput = By.cssSelector("main input[aria-label='Поиск по сайту']");
    private final By applyButton = By.xpath("//main//button[normalize-space(.)='Применить']");
    private final By invalidQuery = By.xpath("//main//*[contains(text(), 'Ключевое слово не может быть короче')]");
    private final By summary = By.xpath("//main//p[contains(., 'По запросу')]");
    private final By resultLinks = By.cssSelector("main a[data-announcement-title]");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigReader.getDuration("wait.web.seconds"));
    }

    public SearchResultsPage open() {
        // Публичная страница поиска доступна независимо от раскрывающегося меню шапки.
        driver.get(URI.create(ConfigReader.getProperty("site.url")).resolve("/search/").toString());
        wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        return this;
    }

    public void searchFor(String query) {
        submit(query);
        // Внешний сайт может перерисовать поле во время инициализации формы.
        // Повторяем ввод только при отображении конкретной ошибки валидации.
        SearchState state = wait.until(d -> {
            if (hasMatchingSummary(query)) return SearchState.RESULTS_READY;
            if (d.findElements(invalidQuery).stream().anyMatch(WebElement::isDisplayed)) return SearchState.INVALID_QUERY;
            return null;
        });
        if (state == SearchState.INVALID_QUERY) {
            if (query.length() < 3) {
                throw new IllegalArgumentException("Ожидается корректный поисковый запрос: " + query);
            }
            // Валидация могла сработать для прежнего (ещё пустого) значения модели.
            // Повторно вводим корректный запрос, даже если его текст сохранился в поле.
            submit(query);
            wait.until(d -> hasMatchingSummary(query));
        }
    }

    private void submit(String query) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.clear();
        input.sendKeys(query);
        wait.until(ExpectedConditions.textToBePresentInElementValue(input, query));
        wait.until(ExpectedConditions.elementToBeClickable(applyButton)).click();
    }

    private enum SearchState { RESULTS_READY, INVALID_QUERY }

    private boolean hasMatchingSummary(String query) {
        String expected = query.toLowerCase(Locale.ROOT);
        return driver.findElements(summary).stream().anyMatch(element ->
                element.isDisplayed() && element.getText().toLowerCase(Locale.ROOT).contains(expected));
    }

    public String getSearchQuery() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).getDomProperty("value");
    }

    public String getSummary() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(summary)).getText();
    }

    public List<String> getResultTitles() {
        return wait.until(d -> {
            List<String> titles = d.findElements(resultLinks).stream()
                    .filter(WebElement::isDisplayed)
                    .map(element -> element.getText().strip())
                    .filter(title -> !title.isEmpty())
                    .toList();
            return titles.isEmpty() ? null : titles;
        });
    }
}
