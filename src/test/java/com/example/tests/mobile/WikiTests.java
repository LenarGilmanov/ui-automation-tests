package com.example.tests.mobile;

import com.example.pages.mobile.ArticleScreen;
import com.example.pages.mobile.SearchScreen;
import com.example.pages.mobile.WikiScreen;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class WikiTests extends BaseMobileTest {
    private WikiScreen prepareHome() {
        WikiScreen home = new WikiScreen(driver);
        home.prepareHomeScreen();
        return home;
    }

    @Test(description = "После запуска приложения отображается строка поиска")
    public void testHomeScreen() {
        Assert.assertTrue(prepareHome().isSearchDisplayed(), "На главном экране должен быть поиск Wikipedia");
    }

    @DataProvider(name = "articles")
    public Object[][] articles() {
        return new Object[][]{
                {"Java (programming language)", "Java (programming language)"},
                {"Python (programming language)", "Python (programming language)"}
        };
    }

    @Test(dataProvider = "articles", description = "Поиск содержит ожидаемую статью")
    public void testSearchArticle(String query, String expectedTitle) {
        SearchScreen search = prepareHome().openSearch();
        search.searchFor(query);
        Assert.assertTrue(search.hasResult(expectedTitle), "Отсутствует результат поиска: " + expectedTitle);
        Assert.assertFalse(search.getResultTitles().isEmpty(), "Список результатов не должен быть пуст");
    }

    @Test(description = "Открывается нужная статья с правильным заголовком")
    public void testOpenArticle() {
        String expectedTitle = "Java (programming language)";
        SearchScreen search = prepareHome().openSearch();
        search.searchFor(expectedTitle);
        ArticleScreen article = search.openArticle(expectedTitle);
        Assert.assertTrue(article.isArticleDisplayed(), "Область статьи не отображается");
        Assert.assertEquals(article.getTitle(expectedTitle).strip(), expectedTitle, "Открылась другая статья");
    }
}
