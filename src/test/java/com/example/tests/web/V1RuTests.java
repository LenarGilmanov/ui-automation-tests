package com.example.tests.web;

import com.example.pages.web.MainPage;
import com.example.pages.web.NewsPage;
import com.example.pages.web.SearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Locale;

public class V1RuTests extends BaseWebTest {
    @Test(description = "Главная страница относится к новостям Волгограда")
    public void testMainPageTitle() {
        MainPage page = new MainPage(driver).open();
        Assert.assertTrue(page.getTitle().toLowerCase(Locale.ROOT).contains("волгоград"),
                "В заголовке вкладки должен быть Волгоград");
        Assert.assertTrue(page.getHeading().toLowerCase(Locale.ROOT).contains("волгоград"),
                "Заголовок страницы должен относиться к Волгограду");
    }

    @DataProvider(name = "searchQueries")
    public Object[][] searchQueries() {
        String oneQuery = System.getProperty("search.query");
        if (oneQuery != null && !oneQuery.isBlank()) {
            return new Object[][]{{oneQuery}};
        }
        return new Object[][]{{"Погода"}, {"Волгоград"}};
    }

    @Test(dataProvider = "searchQueries", description = "Поиск возвращает результаты по введённому запросу")
    public void testSearchFunctionality(String query) {
        SearchResultsPage results = new SearchResultsPage(driver).open();
        results.searchFor(query);
        Assert.assertEquals(results.getSearchQuery(), query, "Запрос не сохранился на странице результатов");
        Assert.assertTrue(results.getSummary().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)),
                "В сводке результатов должен быть запрос: " + query);
        Assert.assertFalse(results.getResultTitles().isEmpty(), "Поиск должен вернуть хотя бы одну новость");
    }

    @Test(description = "При открытии карточки новости заголовок и адрес соответствуют карточке")
    public void testOpenArticle() {
        MainPage.OpenedArticle article = new MainPage(driver).open().openFirstArticle();
        Assert.assertFalse(article.expectedTitle().isBlank(), "У карточки должен быть заголовок");
        Assert.assertEquals(article.page().getTitle(), article.expectedTitle(), "Открылась другая статья");
        Assert.assertEquals(article.page().getPath(), article.expectedPath(), "Адрес статьи отличается от ссылки");
    }

    @Test(description = "Переход в раздел всех новостей")
    public void testAllNewsNavigation() {
        NewsPage news = new MainPage(driver).open().openAllNews();
        Assert.assertEquals(news.getPath(), "/text/", "Ожидается раздел всех новостей");
        Assert.assertEquals(news.getHeading(), "Все новости", "Неверный заголовок раздела");
        Assert.assertTrue(news.getVisibleArticleCount() > 0, "В разделе должны отображаться новости");
    }

    @Test(description = "В нижней части страницы есть ссылка на подписку")
    public void testFooterVisibility() {
        MainPage page = new MainPage(driver).open();
        Assert.assertTrue(page.isFooterDisplayed(), "Футер не отображается");
        Assert.assertTrue(page.isFooterSubscriptionLinkDisplayed(), "В футере должна быть ссылка на подписку");
    }
}
