package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object cho /login (login.jsp). */
public class LoginPage extends BasePage {
    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("btn-login");
    private final By registerLink = By.id("link-register");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login");
        visible(loginButton);
        return this;
    }

    public LoginPage enterCredentials(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        return this;
    }

    /** Đăng nhập và kỳ vọng thành công -> trả về trang quản lý khóa học. */
    public CoursePage loginAs(String username, String password) {
        enterCredentials(username, password);
        click(loginButton);
        return new CoursePage(driver, baseUrl);
    }

    /** Đăng nhập nhưng kỳ vọng thất bại -> vẫn ở lại trang login. */
    public LoginPage loginExpectingFailure(String username, String password) {
        enterCredentials(username, password);
        click(loginButton);
        return this;
    }

    public RegisterPage goToRegister() {
        click(registerLink);
        return new RegisterPage(driver, baseUrl);
    }

    public boolean isErrorDisplayed() {
        return waitPresent(errorMsg);
    }

    public String getErrorMessage() {
        return textOf(errorMsg);
    }

    public boolean isSuccessDisplayed() {
        return waitPresent(successMsg);
    }

    public String getSuccessMessage() {
        return textOf(successMsg);
    }
}
