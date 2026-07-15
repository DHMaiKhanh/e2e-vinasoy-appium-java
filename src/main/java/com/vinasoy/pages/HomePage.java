package com.vinasoy.pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

/**
 * Cross-platform page: same class works for Android and iOS because each
 * field carries both locator annotations; Appium picks the matching one.
 */
public class HomePage extends BasePage {

    @AndroidFindBy(id = "com.vinasoy.app:id/txt_welcome")
    @iOSXCUITFindBy(accessibility = "txt_welcome")
    private WebElement welcomeLabel;

    @AndroidFindBy(id = "com.vinasoy.app:id/btn_menu")
    @iOSXCUITFindBy(accessibility = "btn_menu")
    private WebElement menuButton;

    public HomePage(AppiumDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(org.openqa.selenium.By.xpath("//*[@resource-id='com.vinasoy.app:id/txt_welcome' or @name='txt_welcome']"));
    }

    public String getWelcomeText() {
        return welcomeLabel.getText();
    }

    public void openMenu() {
        click(menuButton);
    }
}
