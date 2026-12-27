# UI Automation Tests

Автоматизированные UI-тесты новостного портала [V1.ru](https://v1.ru/) и Android-приложения Wikipedia. Проект демонстрирует работу с Selenium WebDriver, Appium и TestNG, разделение сценариев и Page Object, явные ожидания и параметризованные тесты.

## Покрытие

### Веб — 5 сценариев, 6 запусков

| Сценарий | Ожидаемый результат |
| --- | --- |
| Главная страница | Заголовок вкладки и H1 относятся к Волгограду |
| Поиск новостей (2 набора данных) | На странице `/search/` выполняется ввод и отправка формы; запрос сохраняется, сводка соответствует запросу, список результатов не пуст |
| Открытие новости | Заголовок и URL соответствуют выбранной карточке |
| Переход в раздел «Все новости» | Открывается `/text/` с нужным заголовком и карточками новостей |
| Футер | Отображается нижняя часть сайта и ссылка на подписку |

### Android — 3 сценария, 4 запуска

| Сценарий | Ожидаемый результат |
| --- | --- |
| Главный экран | Доступна строка поиска Wikipedia |
| Поиск (Java и Python) | В результатах есть конкретная ожидаемая статья |
| Открытие статьи | Открывается область чтения и доступен точный заголовок статьи Java |

Каждый тест имеет собственную сессию WebDriver или AndroidDriver. Тесты не используют состояние предыдущего теста. Для синхронизации применяются явные ожидания; фиксированных `Thread.sleep()` и глобальных неявных ожиданий нет.

## Стек и окружение

- **JDK 17** (именно JDK, не только JRE), Maven 3.9.x.
- Selenium WebDriver 4.16.1 и TestNG 7.9.0.
- Google Chrome; встроенный Selenium Manager подбирает драйвер браузера при наличии доступа к сети. WebDriverManager отдельно не нужен.
- Appium Java Client 9.0.0, совместимый с выбранной версией Selenium.
- Для Android: Node.js 22 LTS, npm, Appium Server 2.19.0, UiAutomator2 4.2.9, Android Studio, Android SDK Platform-Tools и Build-Tools.
- Рекомендуемый эмулятор: Android 14 (API 34), Google APIs, x86_64 на Windows, язык English (United States), интернет доступен.
- Зафиксированная версия Wikipedia: `50563-r-2025-12-11` (официальная стабильная сборка). APK скачивается отдельно и проверяется по SHA-256, а не хранится в Git. Можно указать другую сборку через `-Dapp.path=...`, но тогда локаторы нужно проверять заново.

## Структура

```text
src/test/
├── java/com/example/
│   ├── pages/
│   │   ├── web/      # MainPage, SearchResultsPage, ArticlePage, NewsPage
│   │   └── mobile/   # WikiScreen, SearchScreen, ArticleScreen
│   ├── tests/
│   │   ├── web/      # BaseWebTest, V1RuTests
│   │   └── mobile/   # BaseMobileTest, WikiTests
│   └── utils/        # ConfigReader, TestArtifacts
└── resources/
    ├── config.properties
    ├── testng-web.xml
    ├── testng-mobile.xml
    ├── testng.xml
    └── apps/         # каталог для APK
scripts/              # загрузка APK с проверкой SHA-256
.github/workflows/    # CI для веб-тестов
```

## Запуск веб-тестов

1. Установить JDK 17, Maven и Chrome. Проверить доступность команд в терминале:

   ```powershell
   java -version
   javac -version
   mvn -version
   ```

2. Открыть терминал в корневой папке (рядом с `pom.xml`). Запустить:

   ```powershell
   mvn clean test
   ```

   По умолчанию запускается **только веб-набор**. То же самое явно: `mvn -Pweb clean test`.

3. Запуск без графического окна Chrome:

   ```powershell
   mvn -Pweb "-Dbrowser.headless=true" clean test
   ```

4. Запуск одного метода:

   ```powershell
   mvn "-Dtest=V1RuTests#testOpenArticle" test
   ```

   Один конкретный поисковый запрос при отладке:

   ```powershell
   mvn "-Dtest=V1RuTests#testSearchFunctionality" "-Dsearch.query=Волгоград" test
   ```

При первом запуске Maven загрузит зависимости, а Selenium Manager при необходимости — ChromeDriver. Если автоматическая загрузка драйвера недоступна, можно установить соответствующий установленному Chrome ChromeDriver, добавить его в `PATH` либо передать `-Dwebdriver.chrome.driver=...`.

## Запуск мобильных тестов (Windows)

### 1. Установить Android Studio и Android SDK

В Android Studio открыть **SDK Manager** и установить Android SDK Platform 34, Platform-Tools, Build-Tools и Android Emulator. В Device Manager создать и запустить виртуальное устройство Android 14 (Google APIs). Проверить интернет на устройстве и выбрать English (United States). Рекомендуется отдельный тестовый эмулятор: Appium сбрасывает тестовое состояние Wikipedia при создании сеанса.

В переменных окружения Windows указать `JAVA_HOME` (папка JDK 17), `ANDROID_HOME` (папка установленного Android SDK). Типичный путь SDK: `%LOCALAPPDATA%\Android\Sdk`. Добавить в `PATH` `%ANDROID_HOME%\platform-tools` и `%ANDROID_HOME%\emulator`. После изменения переменных открыть новый PowerShell.

```powershell
adb version
adb devices
```

Устройство должно отображаться со статусом `device`, например `emulator-5554`.

### 2. Установить Appium Server и драйвер

Установить Node.js 22 LTS. В PowerShell:

```powershell
node -v
npm -v
npm install -g appium@2.19.0
appium driver install uiautomator2@4.2.9
appium driver list --installed
appium driver doctor uiautomator2
```

Если уже установлен другой Appium, использовать совместимую пару сервера и драйвера или отдельное окружение. UiAutomator2 5.x и выше не предназначен для Appium 2.

В отдельном терминале, который нужно оставить открытым, запустить локальный сервер:

```powershell
appium --address 127.0.0.1 --port 4723
```

Адрес по умолчанию: `http://127.0.0.1:4723/` (без `/wd/hub`).

### 3. Скачать и установить Wikipedia

Из корневой папки проекта выполнить:

```powershell
powershell -NoProfile -File .\scripts\download-wikipedia.ps1
adb install -r .\src\test\resources\apps\wikipedia.apk
```

На macOS/Linux аналогично: `bash scripts/download-wikipedia.sh`, затем `adb install -r src/test/resources/apps/wikipedia.apk`.

Скрипт загружает APK непосредственно из [официального каталога стабильных релизов Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/) и проверяет его контрольную сумму. Если в папке уже находится другой APK, скрипт не перезаписывает его. При запуске Appium использует этот же файл. При необходимости можно скачать файл вручную: [wikipedia-50563-r-2025-12-11.apk](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50563-r-2025-12-11.apk) и поместить под именем `wikipedia.apk` в `src/test/resources/apps/`.

SHA-256 зафиксированного файла:

```text
d24ffda45c00c26907e78be5dbab7d7511b3159a58c0038311b2e6545faa866e
```

### 4. Выполнить тесты

При запущенных Appium и эмуляторе в отдельном терминале:

```powershell
mvn -Pmobile clean test
```

Если ID эмулятора другой, взять его из `adb devices`:

```powershell
mvn -Pmobile "-Ddevice.udid=emulator-5556" clean test
```

Все тесты последовательно:

```powershell
mvn -Pall clean test
```

Также можно открыть `testng-web.xml`, `testng-mobile.xml` или `testng.xml` в IntelliJ IDEA и запустить соответствующий набор через контекстное меню **Run**.

## Конфигурация

Значения берутся из `src/test/resources/config.properties`; параметры Maven `-Dключ=значение` имеют приоритет.

| Ключ | Назначение |
| --- | --- |
| `site.url` | Адрес V1.ru |
| `browser.headless` | Запуск Chrome без окна |
| `browser.binary` | Необязательный путь к исполняемому файлу Chrome |
| `browser.proxy` | Необязательный прокси Chrome, например `http://host:port` |
| `wait.web.seconds` | Таймаут ожиданий веб-интерфейса |
| `appium.server.url` | URL Appium Server |
| `platform.name`, `automation.name` | Android и UiAutomator2 |
| `device.name`, `device.udid` | Имя и идентификатор Android-устройства |
| `app.path` | Путь к APK относительно корня проекта либо абсолютный путь |
| `app.language`, `app.locale` | Английский язык и регион США |
| `wait.mobile.seconds` | Таймаут ожиданий мобильного интерфейса |

## Отчёты и CI

После выполнения тестов Maven Surefire сохраняет отчёты в `target/surefire-reports/`. Например, `TEST-*.xml` содержит число выполненных, упавших и пропущенных тестов, а `emailable-report.html` / `index.html` — HTML-отчёты TestNG, если они сформированы. При падении теста с активным драйвером скриншот сохраняется в `target/screenshots/` (если сеанс недоступен, скриншот может не сохраниться).

GitHub Actions при push / pull request или ручном запуске выполняет только веб-набор в headless-режиме. Отчёты и скриншоты выгружаются как артефакт `web-test-results`. Мобильные тесты запускаются локально с Appium и Android-устройством.

## Диагностика

- `release version 17 not supported`: проверить, что Maven использует полноценный JDK 17 или новее с `javac`, а не JRE.
- `SessionNotCreatedException` в веб-тестах: проверить Chrome, соответствие ChromeDriver версии браузера и доступность Selenium Manager.
- `Connection refused` для Appium: убедиться, что локальный сервер запущен на ожидаемом адресе.
- APK отсутствует: выполнить скрипт из раздела мобильной настройки.
- `TimeoutException`: проверить сеть, актуальность интерфейса и версию приложения; в Chrome DevTools и Appium Inspector уточнить локатор элемента. Для Android использовать UI-дерево именно зафиксированной версии приложения.

## Проверка реализации

Maven успешно компилирует все 13 Java-исходников для Java 17. Результаты реальных прогонов и ограничения описаны в [docs/validation.md](docs/validation.md). Интерфейс сайта и его поисковая выдача исследованы в Chrome; локаторы Wikipedia сверены с ресурсами [исходного кода релиза](https://github.com/wikimedia/apps-android-wikipedia/tree/r/50563-r-2025-12-11), APK получен из официального источника и проверен по SHA-256. Полная воспроизводимость мобильных сценариев зависит от доступного Android-устройства и сети; необходимо выполнить наборы в целевом окружении перед сдачей проекта. Фактические отчёты создаются при запуске, примеры успешных прогонов не подменяют отчёт тестирования.

## Полезные ссылки

- [Selenium — документация](https://www.selenium.dev/documentation/)
- [TestNG — документация](https://testng.org/)
- [Appium — документация](https://appium.io/docs/)
- [Appium Java Client — совместимость](https://github.com/appium/java-client/blob/master/docs/compatibility.md)
- [Официальный каталог APK Wikipedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/)
