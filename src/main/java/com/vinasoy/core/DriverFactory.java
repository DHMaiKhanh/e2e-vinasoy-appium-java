package com.vinasoy.core;

import com.vinasoy.config.ConfigManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Paths;
import java.time.Duration;

/**
 * Builds an AppiumDriver per platform. Capabilities come from config files so
 * switching device/app under test never requires touching test code.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static AppiumDriver create(Platform platform) {
        try {
            URL serverUrl = new URL(ConfigManager.get("appium.server.url", "http://127.0.0.1:4723"));
            AppiumDriver driver = switch (platform) {
                case ANDROID -> new AndroidDriver(serverUrl, buildAndroidOptions());
                case IOS -> new IOSDriver(serverUrl, buildIOSOptions());
            };
            driver.manage().timeouts().implicitlyWait(
                    Duration.ofSeconds(ConfigManager.getInt("implicit.wait.seconds", 5)));
            LOG.info("Driver created for platform={}", platform);
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid Appium server URL in config", e);
        }
    }

    private static UiAutomator2Options buildAndroidOptions() {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName(ConfigManager.get("device.name", "Android Emulator"));
        options.setPlatformVersion(ConfigManager.get("platform.version"));
        options.setAutomationName("UiAutomator2");

        String appPath = ConfigManager.get("app.path");
        if (appPath != null && !appPath.isBlank()) {
            options.setApp(Paths.get(appPath).toAbsolutePath().toString());
        } else {
            options.setAppPackage(ConfigManager.get("app.package"));
            options.setAppActivity(ConfigManager.get("app.activity"));
        }
        options.setNoReset(ConfigManager.getBoolean("no.reset", true));
        options.setNewCommandTimeout(Duration.ofSeconds(ConfigManager.getInt("new.command.timeout.seconds", 120)));
        return options;
    }

    private static XCUITestOptions buildIOSOptions() {
        XCUITestOptions options = new XCUITestOptions();
        options.setDeviceName(ConfigManager.get("device.name", "iPhone Simulator"));
        options.setPlatformVersion(ConfigManager.get("platform.version"));
        options.setAutomationName("XCUITest");

        String appPath = ConfigManager.get("app.path");
        if (appPath != null && !appPath.isBlank()) {
            options.setApp(Paths.get(appPath).toAbsolutePath().toString());
        } else {
            options.setBundleId(ConfigManager.get("app.bundle.id"));
        }
        options.setNoReset(ConfigManager.getBoolean("no.reset", true));
        options.setNewCommandTimeout(Duration.ofSeconds(ConfigManager.getInt("new.command.timeout.seconds", 120)));
        return options;
    }
}
