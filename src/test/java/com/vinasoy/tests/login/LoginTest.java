package com.vinasoy.tests.login;

import com.vinasoy.base.BaseTest;
import com.vinasoy.listeners.RetryAnalyzer;
import com.vinasoy.pages.HomePage;
import com.vinasoy.pages.android.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("Vinasoy Mobile App")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(description = "Login with valid credentials navigates to Home",
            retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies a user with valid credentials lands on the Home screen")
    public void loginWithValidCredentialsShouldSucceed() {
        LoginPage loginPage = new LoginPage(driver());
        HomePage homePage = loginPage.login("valid_user", "valid_password");

        Assert.assertTrue(homePage.isLoaded(), "Home screen should be displayed after successful login");
    }

    @Test(description = "Login with invalid credentials shows an error",
            dataProvider = "invalidCredentials")
    @Severity(SeverityLevel.CRITICAL)
    public void loginWithInvalidCredentialsShouldShowError(String username, String password) {
        LoginPage loginPage = new LoginPage(driver());
        loginPage.login(username, password);

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Error message should be displayed for invalid login");
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"wrong_user", "wrong_password"},
                {"", ""},
                {"valid_user", "wrong_password"},
        };
    }
}
