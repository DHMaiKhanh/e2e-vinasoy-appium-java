package com.vinasoy.pages;

import com.vinasoy.utils.GestureUtils;
import com.vinasoy.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.time.Duration;

/**
 * Common capabilities every Page Object needs. Platform-specific pages extend
 * this and use @AndroidFindBy / @iOSXCUITFindBy on their elements.
 */
public abstract class BasePage {

    protected final AppiumDriver driver;

    protected BasePage(AppiumDriver driver) {
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    protected WebElement waitVisible(By locator) {
        return WaitUtils.waitForVisible(driver, locator);
    }

    protected WebElement waitClickable(By locator) {
        return WaitUtils.waitForClickable(driver, locator);
    }

    protected void click(WebElement element) {
        element.click();
    }

    protected void type(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    protected boolean isDisplayed(By locator) {
        return WaitUtils.isDisplayed(driver, locator, 5);
    }

    protected void swipeUp() {
        GestureUtils.swipe(driver, GestureUtils.Direction.UP);
    }

    protected void swipeDown() {
        GestureUtils.swipe(driver, GestureUtils.Direction.DOWN);
    }
}
