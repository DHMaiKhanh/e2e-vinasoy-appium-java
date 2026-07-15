package com.vinasoy.utils;

import io.appium.java_client.AppiumDriver;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR = "target/screenshots";

    private ScreenshotUtils() {
    }

    public static byte[] captureAsBytes(AppiumDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static String captureToFile(AppiumDriver driver, String testName) {
        File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String fileName = testName.replaceAll("[^a-zA-Z0-9-_]", "_") + "_" + System.nanoTime() + ".png";
        File destination = Paths.get(SCREENSHOT_DIR, fileName).toFile();
        try {
            FileUtils.copyFile(source, destination);
            return destination.getAbsolutePath();
        } catch (IOException e) {
            LOG.warn("Failed to save screenshot for test {}", testName, e);
            return null;
        }
    }
}
