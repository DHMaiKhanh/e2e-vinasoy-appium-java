# Bắt đầu với Appium E2E (Vinasoy)

Checklist các bước cần làm khi mới bắt đầu chạy project automation test này.

## 1. Kiểm tra môi trường cài đặt

- Java 17+, Maven 3.9+
- Node.js + Appium server 2.x:
  ```bash
  npm install -g appium
  appium driver install uiautomator2 xcuitest
  ```
- Android: Android Studio (SDK, emulator) hoặc thiết bị thật đã bật USB debugging
- iOS (chỉ trên Mac): Xcode + driver `xcuitest` + simulator hoặc máy thật có ký WebDriverAgent

## 2. Cấu hình app cần test

Sửa file cấu hình tương ứng trong `src/test/resources/config/`:
- `android-staging.properties`
- `android-production.properties`
- `ios-staging.properties`

```properties
# Trỏ trực tiếp tới file build...
app.path=/duong/dan/toi/vinasoy.apk

# ...hoặc dùng app đã cài sẵn trên máy/thiết bị:
app.package=com.vinasoy.app
app.activity=com.vinasoy.app.MainActivity
```

## 3. Cập nhật locator thật

Các locator trong `pages/android/LoginPage.java`, `pages/HomePage.java`, v.v. hiện đang là
placeholder. Dùng Appium Inspector để lấy giá trị `resource-id` / `accessibility id` thật từ app
rồi cập nhật lại Page Object tương ứng.

## 4. Khởi động Appium server

Chạy ở terminal riêng, để chạy nền trong suốt quá trình test:

```bash
appium
```

## 5. Chạy test

Android staging:

```bash
mvn clean test -Dplatform=android -Denv=staging
```

iOS staging:

```bash
mvn clean test -Dplatform=ios -Denv=staging
```

Override một property bất kỳ mà không cần sửa file:

```bash
mvn clean test -Dplatform=android -Denv=staging -Ddevice.name="Pixel_7_API_33" -Dapp.path=/path/to/app.apk
```

## 6. Xem báo cáo Allure

```bash
mvn allure:report
mvn allure:serve
```

## Thêm tính năng/test mới

1. Thêm locator/action vào Page Object mới hoặc đã có trong `pages/` (hoặc `pages/android`,
   `pages/ios` cho màn hình riêng từng platform).
2. Thêm class test dưới `src/test/java/com/vinasoy/tests/<feature>/`, kế thừa `BaseTest`.
3. Đăng ký class trong `src/test/resources/suites/testng.xml`.
4. Gắn annotation Allure (`@Epic`, `@Feature`, `@Severity`) để phục vụ báo cáo.

## Tham khảo thêm

- [README.md](../README.md) — kiến trúc tổng thể, nguyên tắc thiết kế
- [TEST_EXECUTION_FLOW.md](TEST_EXECUTION_FLOW.md) — luồng thực thi test chi tiết
