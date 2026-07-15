package com.vinasoy.base;

import com.vinasoy.config.ConfigManager;
import com.vinasoy.core.DriverManager;
import com.vinasoy.core.Platform;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Every test class extends this. Handles config loading and per-test driver
 * lifecycle so individual test classes stay free of setup/teardown noise.
 */
public abstract class BaseTest {

    protected static final Logger LOG = LogManager.getLogger(BaseTest.class);

    @BeforeSuite(alwaysRun = true)
    public void loadConfig() {
        ConfigManager.load();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        Platform platform = Platform.from(ConfigManager.get("platform", "android"));
        DriverManager.initDriver(platform);
        LOG.info("Test session started on platform={}", platform);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
        LOG.info("Test session ended");
    }

    protected AppiumDriver driver() {
        return DriverManager.getDriver();
    }
}
