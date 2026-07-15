package com.vinasoy.listeners;

import com.vinasoy.config.ConfigManager;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to `retry.max.count` times (default 1). Attach via
 * @Test(retryAnalyzer = RetryAnalyzer.class) or globally in testng.xml.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetries = ConfigManager.getInt("retry.max.count", 1);
        if (attempt < maxRetries) {
            attempt++;
            return true;
        }
        return false;
    }
}
