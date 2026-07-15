# Vinasoy Mobile E2E Automation (Appium + Java)

Enterprise-style Appium test automation framework for the Vinasoy mobile app
(Android + iOS), built with Java, Maven, TestNG, and the Page Object Model.

## Architecture

```
src/main/java/com/vinasoy/
  config/          ConfigManager - loads platform/env properties, allows -D overrides
  core/             Platform, DriverFactory (builds AndroidDriver/IOSDriver from config),
                    DriverManager (ThreadLocal driver, safe for parallel runs)
  utils/            WaitUtils, GestureUtils (W3C swipe/tap), ScreenshotUtils
  pages/            BasePage + cross-platform pages (HomePage) and
                    platform-specific pages (pages/android/LoginPage, pages/ios/...)

src/test/java/com/vinasoy/
  base/             BaseTest - config load + per-test driver lifecycle
  listeners/         TestListener (Allure screenshot on failure), RetryAnalyzer
  tests/             Test classes grouped by feature (tests/login/LoginTest, ...)

src/test/resources/
  config/            android-staging.properties, android-production.properties, ios-staging.properties
  suites/            testng.xml
  log4j2.xml, allure.properties
```

Design principles:
- **One driver per thread** (`DriverManager`) so `parallel="tests"` in `testng.xml` is safe out of the box.
- **Zero hardcoded capabilities** — every device/app value comes from a config file or a `-D` system property override, so pointing at a different build/device/env never touches test code.
- **Page Object Model** with `BasePage` helpers (`waitVisible`, `click`, `swipeUp`, ...) so page classes stay declarative.
- **Cross-platform pages** use both `@AndroidFindBy` and `@iOSXCUITFindBy` on the same field when the app shares screen structure; platform-only screens live under `pages/android` or `pages/ios`.

## Prerequisites

- Java 17+, Maven 3.9+
- Node.js + Appium server 2.x: `npm install -g appium && appium driver install uiautomator2 xcuitest`
- Android: Android Studio (SDK, emulator) or a real device with USB debugging
- iOS (Mac only): Xcode + `xcuitest` driver + a simulator or a real device with WebDriverAgent signed

## Configure your app under test

Edit `src/test/resources/config/android-staging.properties` (and the iOS/production equivalents):

```properties
# Point directly at a build...
app.path=/absolute/path/to/vinasoy.apk
# ...or reuse an already-installed app:
app.package=com.vinasoy.app
app.activity=com.vinasoy.app.MainActivity
```

Then update the locators in `pages/android/LoginPage.java` / `pages/HomePage.java` to match the real
app (use Appium Inspector to grab real `resource-id` / `accessibility id` values) — the current ones
are placeholders.

## Running tests

Start Appium server (separate terminal):

```bash
appium
```

Run the Android staging suite:

```bash
mvn clean test -Dplatform=android -Denv=staging
```

Run iOS:

```bash
mvn clean test -Dplatform=ios -Denv=staging
```

Override any single property ad-hoc without editing files:

```bash
mvn clean test -Dplatform=android -Denv=staging -Ddevice.name="Pixel_7_API_33" -Dapp.path=/path/to/app.apk
```

Generate and view the Allure report:

```bash
mvn allure:report
mvn allure:serve
```

## CI

`.github/workflows/mobile-e2e.yml` runs the Android suite on an emulator via
`reactivecircus/android-emulator-runner`, publishes the Allure report, and uploads logs/screenshots
on failure. Trigger manually (`workflow_dispatch`, choose platform/env) or on PRs to `main`/`develop`.

## Adding a new feature

1. Add locators/actions to a new or existing Page Object under `pages/` (or `pages/android`, `pages/ios`
   for platform-only screens).
2. Add a test class under `src/test/java/com/vinasoy/tests/<feature>/`, extending `BaseTest`.
3. Register the class in `src/test/resources/suites/testng.xml`.
4. Tag with Allure annotations (`@Epic`, `@Feature`, `@Severity`) for reporting.
