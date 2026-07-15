package com.vinasoy.listeners;

import com.vinasoy.core.DriverManager;
import com.vinasoy.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

/**
 * Attaches a screenshot to the Allure report whenever a test fails, and logs
 * pass/fail/skip transitions. Registered via testng.xml <listeners>.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("Test failed: {}", result.getName(), result.getThrowable());
        try {
            byte[] screenshot = ScreenshotUtils.captureAsBytes(DriverManager.getDriver());
            Allure.addAttachment(result.getName() + "-failure", new ByteArrayInputStream(screenshot));
        } catch (Exception e) {
            LOG.warn("Could not capture failure screenshot for {}", result.getName(), e);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("Test passed: {}", result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("Test skipped: {}", result.getName());
    }
}
