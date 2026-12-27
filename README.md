# UI Automation Tests

Учебный проект по автоматизации тестирования сайта [V1.ru](https://v1.ru/) и Android-приложения Wikipedia.

Веб-тесты написаны с использованием Selenium, мобильные — с помощью Appium. Для организации и запуска тестов используется TestNG, для сборки проекта — Maven.

## Тестовые сценарии

**V1.ru:**

- Проверка заголовка главной страницы.
- Поиск новостей по запросам «Погода» и «Волгоград».
- Открытие новости и проверка её заголовка и URL.
- Переход в раздел «Все новости».
- Проверка футера и ссылки на подписку.

**Wikipedia:**

- Проверка главного экрана приложения.
- Поиск статей о языках программирования Java и Python.
- Открытие статьи о Java и проверка её заголовка.

Всего 8 тестовых сценариев (10 выполнений с учётом параметризации через `DataProvider`).

## Технологии

- Java 17
- Maven 3.9.x
- Selenium WebDriver 4.16.1
- TestNG 7.9.0
- Appium Java Client 9.0.0
- Google Chrome
- Appium Server 2.19.0 и UiAutomator2 4.2.9
- Android Studio и Android SDK
- Node.js 22 LTS и npm (для Appium)

## Структура проекта

```text
src/test/
├── java/com/example/
│   ├── pages/
│   │   ├── web/       # Страницы сайта
│   │   └── mobile/    # Экраны Wikipedia
│   ├── tests/
│   │   ├── web/       # Веб-тесты
│   │   └── mobile/    # Мобильные тесты
│   └── utils/         # Конфигурация и скриншоты
└── resources/
    ├── config.properties
    ├── testng-web.xml
    ├── testng-mobile.xml
    ├── testng.xml
    └── apps/          # APK Wikipedia
```

В проекте используется Page Object Model. Локаторы и методы работы с интерфейсом находятся в пакетах `pages`, проверки — в `tests`. Драйвер создаётся перед каждым тестом и закрывается после его выполнения. Для ожидания элементов используется `WebDriverWait`.

## Запуск веб-тестов

Установить JDK 17, Maven и Google Chrome. Проверить, что Java и Maven доступны из терминала:

```bash
java -version
javac -version
mvn -version
```

Открыть терминал в корневой папке проекта (там, где находится `pom.xml`):

```bash
mvn clean test
```

По умолчанию запускаются только веб-тесты. Можно также указать профиль явно:

```bash
mvn -Pweb clean test
```

Запуск Chrome без графического окна:

```powershell
mvn -Pweb "-Dbrowser.headless=true" clean test
```

Selenium Manager автоматически подбирает драйвер Chrome при наличии доступа к сети. При необходимости путь к скачанному ChromeDriver можно передать параметром `-Dwebdriver.chrome.driver=...`.

## Запуск мобильных тестов (Windows)

### 1. Настройка эмулятора

Установить Android Studio. Через SDK Manager установить Android SDK Platform 34, Platform-Tools, Build-Tools и Android Emulator.

В Device Manager создать и запустить эмулятор с Android 14 (API 34, Google APIs, x86_64). Установить английский язык (English, United States) и проверить подключение к интернету.

Настроить переменные окружения:

- `JAVA_HOME` — путь к JDK 17.
- `ANDROID_HOME` — путь к Android SDK (обычно `%LOCALAPPDATA%\Android\Sdk`).
- Добавить `%ANDROID_HOME%\platform-tools` и `%ANDROID_HOME%\emulator` в PATH.

Проверить подключение устройства в новом терминале PowerShell:

```powershell
adb devices
```

Например, устройство `emulator-5554` должно иметь статус `device`.

### 2. Установка Appium

Установить Node.js 22 LTS. Затем выполнить в PowerShell:

```powershell
npm install -g appium@2.19.0
appium driver install uiautomator2@4.2.9
appium driver list --installed
appium driver doctor uiautomator2
```

Запустить сервер Appium и оставить терминал открытым:

```powershell
appium --address 127.0.0.1 --port 4723
```

### 3. Установка Wikipedia

Для тестов используется стабильная версия приложения `50563-r-2025-12-11`.

Загрузить APK из [официального каталога Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/) и установить его на эмулятор. Из корня проекта в PowerShell:

```powershell
powershell -NoProfile -File .\scripts\download-wikipedia.ps1
adb install -r .\src\test\resources\apps\wikipedia.apk
```

На Linux или macOS для загрузки можно использовать `bash scripts/download-wikipedia.sh`. Скрипты проверяют контрольную сумму APK. Сам APK не хранится в Git.

### 4. Запуск тестов

При запущенном эмуляторе и сервере Appium:

```powershell
mvn -Pmobile clean test
```

Если идентификатор устройства отличается от указанного в конфигурации:

```powershell
mvn -Pmobile "-Ddevice.udid=emulator-5556" clean test
```

Для запуска обоих наборов тестов используется команда:

```bash
mvn -Pall clean test
```

Наборы можно запускать и из IntelliJ IDEA через файлы `testng-web.xml`, `testng-mobile.xml` и `testng.xml`.

## Настройки

Основные параметры хранятся в `src/test/resources/config.properties`.

| Параметр | Назначение |
| --- | --- |
| `site.url` | Адрес тестируемого сайта |
| `browser.headless` | Запуск браузера без окна |
| `browser.binary` | Путь к Chrome (необязательно) |
| `browser.proxy` | Прокси браузера (необязательно) |
| `wait.web.seconds` | Время ожидания веб-элементов |
| `appium.server.url` | Адрес сервера Appium |
| `platform.name`, `automation.name` | Android и UiAutomator2 |
| `device.name`, `device.udid` | Параметры устройства |
| `app.path` | Путь к APK |
| `app.language`, `app.locale` | Язык и регион |
| `wait.mobile.seconds` | Время ожидания мобильных элементов |

Настройки можно переопределять параметрами `-Dключ=значение` при запуске Maven.

## Отчёты и результаты

Отчёты TestNG и Maven Surefire после запуска находятся в `target/surefire-reports/` (например, `emailable-report.html` и XML-отчёты). При падении теста скриншот сохраняется в `target/screenshots/`, если сессия драйвера доступна.

Веб-тесты также настроены для запуска через GitHub Actions. Отчёты сохраняются как артефакты CI.

Проект скомпилирован под Java 17. Веб-сценарии проверялись в Chrome 159 в headless-режиме: каждое из шести выполнений прошло хотя бы один раз в ходе нескольких прогонов с промежуточными исправлениями. Полный повторный прогон финальной версии и запуск мобильных тестов на эмуляторе ещё предстоит выполнить. Подробности и пример фактического отчёта приведены в [docs/validation.md](docs/validation.md).