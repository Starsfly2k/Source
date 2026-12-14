package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.utils.TestData;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/** E2E UI: luồng Đăng ký (/register) - BR-AUTH-03, BR-AUTH-04. */
public class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test(groups = "selenium", description = "TC_SE_01 - Đăng ký tài khoản mới thành công")
    public void register_validData_showsSuccessOnLoginPage() {
        String username = TestData.uniqueUsername();
        RegisterPage register = new RegisterPage(driver, BASE_URL).open();
        step("Mở trang đăng ký");

        register.fillForm(username, TestData.uniqueEmail(username), "Pass1234", "Pass1234");
        step("Điền form đăng ký hợp lệ");
        LoginPage login = register.submitExpectingSuccess();

        assertTrue(login.isSuccessDisplayed(), "Phải hiển thị #success-msg trên login.jsp");
        assertTrue(login.getSuccessMessage().contains("Đăng ký thành công"), login.getSuccessMessage());
        step("Đăng ký thành công, chuyển về trang đăng nhập");

        // Xác nhận tài khoản mới dùng được
        assertTrue(login.loginAs(username, "Pass1234").isLoaded(), "Tài khoản vừa đăng ký phải đăng nhập được");
    }

    @Test(groups = "selenium", description = "TC_SE_02 - Đăng ký thất bại khi xác nhận mật khẩu không khớp, giữ lại username/email")
    public void register_passwordMismatch_showsErrorAndKeepsInput() {
        String username = TestData.uniqueUsername();
        String email = TestData.uniqueEmail(username);
        RegisterPage register = new RegisterPage(driver, BASE_URL).open();

        register.fillForm(username, email, "Pass1234", "Khac1234").submitExpectingError();

        assertTrue(register.isErrorDisplayed(), "Phải hiển thị #error-msg");
        assertTrue(register.getErrorMessage().contains("Xác nhận mật khẩu"), register.getErrorMessage());
        assertEquals(register.getUsernameValue(), username, "Phải giữ lại username");
        assertEquals(register.getEmailValue(), email, "Phải giữ lại email");
        step("Báo lỗi xác nhận mật khẩu, vẫn giữ username/email");
    }

    @Test(groups = "selenium", description = "TC_SE_03 - Đăng ký thất bại khi username đã tồn tại (không phân biệt hoa/thường)")
    public void register_duplicateUsername_showsError() {
        RegisterPage register = new RegisterPage(driver, BASE_URL).open();

        register.fillForm("ADMIN", TestData.uniqueEmail(TestData.uniqueUsername()), "Pass1234", "Pass1234")
                .submitExpectingError();

        assertTrue(register.isErrorDisplayed(), "Phải hiển thị #error-msg");
        assertTrue(register.getErrorMessage().contains("đã tồn tại"), register.getErrorMessage());
        step("Báo lỗi trùng tên đăng nhập");
    }
}
