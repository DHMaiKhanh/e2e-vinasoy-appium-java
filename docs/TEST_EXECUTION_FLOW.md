# Luồng thực thi Test Automation - Vinasoy Appium E2E Framework

## 1. Tổng quan

Project là framework test tự động E2E cho mobile app Vinasoy, sử dụng:

- **Ngôn ngữ**: Java 17
- **Build tool**: Maven (`pom.xml`)
- **Test framework**: TestNG 7.10.2
- **Mobile automation**: Appium Java Client 9.2.3 + Selenium 4.21.0
- **Design pattern**: Page Object Model (POM)
- **Report**: Allure
- **CI/CD**: GitHub Actions

## 2. Cấu trúc thư mục

```
src/main/java/com/vinasoy/
├── config/
│   └── ConfigManager.java          # Đọc cấu hình theo platform/env
├── core/
│   ├── DriverFactory.java          # Khởi tạo AndroidDriver/IOSDriver
│   ├── DriverManager.java          # Quản lý driver theo ThreadLocal
│   └── Platform.java               # Enum ANDROID/IOS
├── pages/
│   ├── BasePage.java                # Page Object gốc (PageFactory, wait, click, swipe...)
│   ├── HomePage.java                 # Page dùng chung cho cả Android & iOS
│   └── android/
│       └── LoginPage.java            # Page riêng cho Android
└── utils/
    ├── WaitUtils.java                # Explicit wait helpers
    ├── GestureUtils.java             # Swipe/tap bằng W3C Actions
    └── ScreenshotUtils.java          # Chụp ảnh màn hình

src/test/java/com/vinasoy/
├── base/
│   └── BaseTest.java                 # Setup/teardown chung cho mọi test
├── listeners/
│   ├── TestListener.java             # Log + attach screenshot khi fail
│   └── RetryAnalyzer.java            # Retry test khi fail
└── tests/login/
    └── LoginTest.java                # Test case mẫu (login thành công/thất bại)

src/test/resources/
├── config/
│   ├── android-staging.properties
│   ├── android-production.properties
│   └── ios-staging.properties
├── suites/testng.xml                 # Suite chạy test, khai báo listener, parallel
├── log4j2.xml
└── allure.properties

.github/workflows/mobile-e2e.yml      # CI pipeline (android-e2e job)
```

## 3. Sơ đồ luồng thực thi tổng thể

```
CI (GitHub Actions) hoặc lệnh `mvn test`
   │  truyền -Dplatform=android -Denv=staging (mặc định trong pom.xml)
   ▼
Maven Surefire → đọc suites/testng.xml
   (đăng ký TestListener toàn cục, parallel="tests" thread-count="2")
   │
   ▼
BaseTest.@BeforeSuite loadConfig()
   → ConfigManager.load()
     đọc file config/{platform}-{env}.properties từ classpath
     (giá trị có thể bị override bởi system property -Dkey=value)
   │
   ▼
BaseTest.@BeforeMethod setUp()   ← chạy TRƯỚC MỖI test method
   → đọc key "platform" từ config → Platform.from(...)
   → DriverManager.initDriver(platform)
       → DriverFactory.create(platform)
           - build UiAutomator2Options (Android) / XCUITestOptions (iOS)
             từ các key: device.name, platform.version, app.path
             (hoặc app.package+app.activity / app.bundle.id), no.reset...
           - tạo AndroidDriver/IOSDriver kết nối tới appium.server.url
           - set implicit wait (implicit.wait.seconds)
       → lưu driver vào ThreadLocal (an toàn khi chạy parallel)
   │
   ▼
Test method thực thi (ví dụ LoginTest)
   → new LoginPage(driver())
       BasePage constructor gọi PageFactory.initElements(...)
       để inject các @AndroidFindBy / @iOSXCUITFindBy field
   → loginPage.login(username, password)
       - type() vào ô username/password (clear + sendKeys)
       - click() nút Login
       - nội bộ dùng WaitUtils (waitVisible/waitClickable)
         và GestureUtils (swipe) nếu cần
       - trả về new HomePage(driver) (page tiếp theo, cross-platform)
   → Assert.assertTrue(homePage.isLoaded())
   │
   ├─ Nếu FAIL:
   │    → TestListener.onTestFailure()
   │        - log lỗi
   │        - ScreenshotUtils.captureAsBytes()
   │        - Allure.addAttachment(...) đính screenshot vào report
   │    → Nếu test có @Test(retryAnalyzer = RetryAnalyzer.class)
   │        → retry tối đa retry.max.count lần trước khi báo fail cuối cùng
   │
   ▼
BaseTest.@AfterMethod tearDown()  ← chạy SAU MỖI test method
   → DriverManager.quitDriver()
       - quit session Appium
       - xóa driver khỏi ThreadLocal
   (mỗi test method có 1 session app riêng biệt, độc lập)
   │
   ▼
Ghi kết quả Allure (target/allure-results) trong suốt quá trình chạy
   → mvn allure:report → sinh HTML report tại target/site/allure-maven-plugin
Log ghi vào console + target/logs/automation.log (log4j2.xml)
```

## 4. Chi tiết từng thành phần

### 4.1 ConfigManager (`config/ConfigManager.java`)

- Load 1 lần cho cả suite (`@BeforeSuite`), lưu trong `Properties` static.
- Chọn file: `config/{platform}-{env}.properties`, mặc định `platform=android`, `env=staging` nếu không truyền `-Dplatform`/`-Denv`.
- Thứ tự ưu tiên khi đọc giá trị: **system property > file properties**.
- Cung cấp `get(key)`, `get(key, default)`, `getInt(key)`, `getBoolean(key)`.

### 4.2 DriverFactory / DriverManager (`core/`)

- `DriverFactory.create(Platform)`: build capabilities từ config, tạo `AndroidDriver`/`IOSDriver`.
- `DriverManager`: dùng `ThreadLocal<AppiumDriver>` để mỗi thread test (chạy song song) có driver riêng, tránh xung đột.
- `getDriver()` ném `IllegalStateException` nếu gọi trước khi `initDriver()` – fail-fast.

### 4.3 Page Object Model (`pages/`)

- `BasePage`: khởi tạo bằng `AppiumDriver`, dùng `AppiumFieldDecorator` để wire `@AndroidFindBy`/`@iOSXCUITFindBy`. Cung cấp các thao tác chung: `click`, `type`, `isDisplayed`, `waitVisible`, `waitClickable`, `swipeUp`, `swipeDown`.
- `LoginPage` (`pages/android`): page riêng cho Android, method `login()` trả về `HomePage` (chaining pattern).
- `HomePage` (`pages/`): dùng chung Android/iOS nhờ khai báo cả 2 loại `@FindBy` trên cùng field.

### 4.4 Utils (`utils/`)

- `WaitUtils`: tạo `WebDriverWait` mới mỗi lần gọi, thời gian lấy từ config `explicit.wait.seconds`.
- `GestureUtils`: swipe/tap bằng W3C Actions API (`PointerInput`/`Sequence`), có `swipeUntilVisible` lặp đến khi thấy phần tử hoặc hết số lần thử.
- `ScreenshotUtils`: `captureAsBytes` (đính vào Allure) và `captureToFile` (lưu file PNG vào `target/screenshots`).

### 4.5 Listener & Retry (`listeners/`)

- `TestListener` (implements `ITestListener`): khi test fail → chụp screenshot + đính vào Allure; đăng ký toàn cục qua `<listeners>` trong `testng.xml`.
- `RetryAnalyzer` (implements `IRetryAnalyzer`): retry test theo `retry.max.count`, gắn thủ công vào từng `@Test` cần retry.

### 4.6 Test class mẫu (`tests/login/LoginTest.java`)

1. `loginWithValidCredentialsShouldSucceed`: login đúng → assert `HomePage.isLoaded()`. Có `retryAnalyzer`, `@Severity(BLOCKER)`.
2. `loginWithInvalidCredentialsShouldShowError`: dùng `@DataProvider` với 3 bộ dữ liệu (sai user/pass, để trống, đúng user sai pass) → assert hiển thị lỗi.

## 5. CI/CD (`.github/workflows/mobile-e2e.yml`)

- Trigger: `workflow_dispatch` (nhập platform/env) hoặc `pull_request` vào `main`/`develop`.
- Job `android-e2e` chạy trên `macos-latest`:
  1. Checkout code, setup JDK 17, cache `~/.m2`.
  2. Cài Appium + driver `uiautomator2` qua npm, chạy Appium server nền.
  3. Khởi động Android emulator (`reactivecircus/android-emulator-runner`).
  4. Chạy `mvn -B clean test -Dplatform=... -Denv=...`.
  5. `mvn allure:report` (luôn chạy) → upload report làm artifact.
  6. Nếu fail: upload thêm `target/logs` và `target/screenshots`.
- Chưa có job cho iOS dù đã có sẵn config/code hỗ trợ iOS.

## 6. Ghi chú

- Đây là framework mẫu/khung sườn: chỉ có 1 luồng Page Object hoàn chỉnh (Login → Home), các resource-id trong `LoginPage`/`HomePage` còn là placeholder (TODO thay bằng id thật của app Vinasoy).
- Mỗi test method chạy với 1 session Appium riêng (tạo mới ở `@BeforeMethod`, hủy ở `@AfterMethod`), đảm bảo tính độc lập giữa các test.
