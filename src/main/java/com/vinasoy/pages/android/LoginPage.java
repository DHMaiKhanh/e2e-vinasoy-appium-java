package com.vinasoy.pages.android;

import com.vinasoy.pages.BasePage;
import com.vinasoy.pages.HomePage;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/**
 * Sample Android page object. Replace the resource-ids below with the real
 * Vinasoy app identifiers once available (inspect via Appium Inspector).
 */
public class LoginPage extends BasePage {

    @AndroidFindBy(id = "com.vinasoy.app:id/edt_username")
    private WebElement usernameInput;

    @AndroidFindBy(id = "com.vinasoy.app:id/edt_password")
    private WebElement passwordInput;

    @AndroidFindBy(id = "com.vinasoy.app:id/btn_login")
    private WebElement loginButton;

    @AndroidFindBy(id = "com.vinasoy.app:id/txt_error")
    private WebElement errorMessage;

    public LoginPage(AppiumDriver driver) {
        super(driver);
    }

    public HomePage login(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return new HomePage(driver);
    }

    public String getErrorMessage() {
        return waitVisible(org.openqa.selenium.By.id("com.vinasoy.app:id/txt_error")).getText();
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(org.openqa.selenium.By.id("com.vinasoy.app:id/txt_error"));
    }
}
