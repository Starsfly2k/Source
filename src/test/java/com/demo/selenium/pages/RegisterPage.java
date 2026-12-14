package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object cho /register (register.jsp). */
public class RegisterPage extends BasePage {
    private final By usernameInput = By.id("username");
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By confirmInput = By.id("confirmPassword");
    private final By registerButton = By.id("btn-register");
    private final By errorMsg = By.id("error-msg");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage open() {
        driver.get(baseUrl + "/register");
        visible(registerButton);
        return this;
    }

    public RegisterPage fillForm(String username, String email, String password, String confirm) {
        type(usernameInput, username);
        type(emailInput, email);
        type(passwordInput, password);
        type(confirmInput, confirm);
        return this;
    }

    /** Gửi form hợp lệ -> hệ thống chuyển về login.jsp kèm #success-msg. */
    public LoginPage submitExpectingSuccess() {
        click(registerButton);
        return new LoginPage(driver, baseUrl);
    }

    /** Gửi form sai -> vẫn ở lại trang đăng ký, hiển thị #error-msg. */
    public RegisterPage submitExpectingError() {
        click(registerButton);
        return this;
    }

    public boolean isErrorDisplayed() {
        return waitPresent(errorMsg);
    }

    public String getErrorMessage() {
        return textOf(errorMsg);
    }

    public String getUsernameValue() {
        return visible(usernameInput).getAttribute("value");
    }

    public String getEmailValue() {
        return visible(emailInput).getAttribute("value");
    }
}
