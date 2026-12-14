package com.demo.selenium.tests;

import com.demo.selenium.pages.CoursePage;
import com.demo.selenium.pages.LoginPage;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/** E2E UI: luồng Đăng nhập / Đăng xuất (/login, /logout) - BR-AUTH-01, BR-AUTH-02, BR-AUTH-05. */
public class LoginSeleniumTest extends BaseSeleniumTest {

    @Test(groups = "selenium", description = "TC_SE_04 - Đăng nhập thành công bằng admin/Admin123")
    public void login_validAdmin_redirectsToCourses() {
        LoginPage login = new LoginPage(driver, BASE_URL).open();
        step("Mở trang đăng nhập");

        CoursePage courses = login.loginAs("admin", "Admin123");

        assertTrue(courses.isLoaded(), "Phải hiển thị #welcome-user");
        assertTrue(courses.currentUrl().contains("/courses"), courses.currentUrl());
        assertTrue(courses.getWelcomeText().contains("admin"), courses.getWelcomeText());
        step("Đăng nhập thành công, vào trang quản lý khóa học");
    }

    @Test(groups = "selenium", description = "TC_SE_05 - Đăng nhập sai mật khẩu hiển thị lỗi và ở lại trang /login")
    public void login_wrongPassword_showsError() {
        LoginPage login = new LoginPage(driver, BASE_URL).open();

        login.loginExpectingFailure("admin", "SaiMatKhau9");

        assertTrue(login.isErrorDisplayed(), "Phải hiển thị #error-msg");
        assertTrue(login.currentUrl().contains("/login"), login.currentUrl());
        step("Báo lỗi sai thông tin đăng nhập");
    }

    @Test(groups = "selenium", description = "TC_SE_06 - Tài khoản bị khóa (locked/Locked123) không đăng nhập được")
    public void login_lockedAccount_showsLockedMessage() {
        LoginPage login = new LoginPage(driver, BASE_URL).open();

        login.loginExpectingFailure("locked", "Locked123");

        assertTrue(login.isErrorDisplayed(), "Phải hiển thị #error-msg");
        assertTrue(login.getErrorMessage().contains("khóa"), login.getErrorMessage());
        step("Báo lỗi tài khoản bị khóa");
    }

    @Test(groups = "selenium", description = "TC_SE_07 - Đăng xuất rồi truy cập /courses bị chuyển về /login")
    public void logout_thenAccessCourses_redirectsToLogin() {
        CoursePage courses = loginAsAdmin();
        assertTrue(courses.isLoaded());

        LoginPage login = courses.logout();
        step("Sau khi đăng xuất");
        assertTrue(login.currentUrl().contains("/login"), login.currentUrl());

        courses.open();
        assertTrue(driver.getCurrentUrl().contains("/login"), "Chưa đăng nhập phải bị chuyển về /login: " + driver.getCurrentUrl());
        step("Truy cập /courses khi đã đăng xuất -> về /login");
    }
}
