package com.vinasoy.utils;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * W3C-Actions based swipe/tap/scroll gestures shared across Android and iOS pages.
 */
public final class GestureUtils {

    private GestureUtils() {
    }

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public static void swipe(AppiumDriver driver, Direction direction) {
        Dimension size = driver.manage().window().getSize();
        int centerX = size.width / 2;
        int startY = (int) (size.height * 0.8);
        int endY = (int) (size.height * 0.2);
        int startX = (int) (size.width * 0.8);
        int endX = (int) (size.width * 0.2);

        switch (direction) {
            case UP -> performSwipe(driver, centerX, startY, centerX, endY);
            case DOWN -> performSwipe(driver, centerX, endY, centerX, startY);
            case LEFT -> performSwipe(driver, startX, size.height / 2, endX, size.height / 2);
            case RIGHT -> performSwipe(driver, endX, size.height / 2, startX, size.height / 2);
        }
    }

    public static void swipeUntilVisible(AppiumDriver driver, Direction direction, int maxAttempts,
                                          java.util.function.BooleanSupplier isVisible) {
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            if (isVisible.getAsBoolean()) {
                return;
            }
            swipe(driver, direction);
        }
        throw new org.openqa.selenium.NoSuchElementException(
                "Element not found after " + maxAttempts + " swipe attempts");
    }

    public static void tap(AppiumDriver driver, WebElement element) {
        Point location = element.getLocation();
        Dimension size = element.getSize();
        int x = location.getX() + size.getWidth() / 2;
        int y = location.getY() + size.getHeight() / 2;
        performTap(driver, x, y);
    }

    private static void performSwipe(AppiumDriver driver, int startX, int startY, int endX, int endY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 0);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(new Pause(finger, Duration.ofMillis(100)));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(400), PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(swipe));
    }

    private static void performTap(AppiumDriver driver, int x, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 0);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(new Pause(finger, Duration.ofMillis(50)));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(tap));
    }
}
