package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test tầng Service: AuthService (BR-AUTH-01 .. BR-AUTH-04).
 * Mỗi test chạy trên dữ liệu sạch nhờ DataStore.reset().
 */
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    // ---------- BR-AUTH-01 / BR-AUTH-02: Đăng nhập ----------

    @Test
    @DisplayName("TC_JU_01 - Đăng nhập thành công với tài khoản hợp lệ")
    void login_validAdmin_returnsUser() {
        User user = authService.login("admin", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02 - Username không phân biệt hoa/thường và được trim()")
    void login_usernameCaseInsensitiveAndTrimmed() {
        User user = authService.login("  ADMIN  ", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
    }

    @ParameterizedTest(name = "TC_JU_03 - Sai thông tin [{0}/{1}] -> null")
    @CsvSource({
            "admin, admin123",      // sai hoa/thường mật khẩu
            "admin, WrongPass1",    // sai mật khẩu
            "ghost, Admin123",      // username không tồn tại
    })
    @DisplayName("TC_JU_03 - Đăng nhập sai thông tin trả về null")
    void login_wrongCredentials_returnsNull(String username, String password) {
        assertNull(authService.login(username, password));
    }

    @ParameterizedTest(name = "TC_JU_04 - username rỗng/null [{0}] -> null")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("TC_JU_04 - Username null/rỗng/chỉ khoảng trắng trả về null")
    void login_blankUsername_returnsNull(String username) {
        assertNull(authService.login(username, "Admin123"));
    }

    @ParameterizedTest(name = "TC_JU_04b - password rỗng/null [{0}] -> null")
    @NullAndEmptySource
    @DisplayName("TC_JU_04b - Password null/rỗng trả về null")
    void login_blankPassword_returnsNull(String password) {
        assertNull(authService.login("admin", password));
    }

    @Test
    @DisplayName("TC_JU_05 - Tài khoản bị khóa ném IllegalStateException")
    void login_lockedAccount_throwsIllegalState() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_06 - Tài khoản bị khóa nhưng sai mật khẩu -> null (không lộ trạng thái khóa)")
    void login_lockedAccountWrongPassword_returnsNull() {
        assertNull(authService.login("locked", "SaiMatKhau1"));
    }

    // ---------- BR-AUTH-03: isValidPassword (biên 6..32) ----------

    @ParameterizedTest(name = "TC_JU_07 - isValidPassword(\"{0}\") = {1}")
    @CsvSource({
            "abc12,                           false", // 5 ký tự (biên dưới - 1)
            "abc123,                          true",  // 6 ký tự (biên dưới)
            "abcdefghijklmnopqrstuvwxyz12345a, true", // 32 ký tự (biên trên)
            "abcdefghijklmnopqrstuvwxyz12345ab, false", // 33 ký tự (biên trên + 1)
            "abcdefgh,                        false", // thiếu chữ số
            "12345678,                        false", // thiếu chữ cái
            "abc 1234,                        false", // chứa khoảng trắng
    })
    @DisplayName("TC_JU_07 - isValidPassword theo phân vùng tương đương & giá trị biên")
    void isValidPassword_boundaries(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_08 - isValidPassword(null) = false")
    void isValidPassword_null_returnsFalse() {
        assertFalse(authService.isValidPassword(null));
    }

    // ---------- BR-AUTH-03 / BR-AUTH-04: Đăng ký ----------

    @Test
    @DisplayName("TC_JU_09 - Đăng ký thành công: role=USER, active=true, ID tự tăng")
    void register_valid_createsUser() {
        User created = authService.register("newuser", "new@mail.com", "Pass123", "Pass123");
        assertEquals(4, created.getId());           // seed có 3 user -> id kế tiếp = 4
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertNotNull(authService.login("newuser", "Pass123"));
    }

    @ParameterizedTest(name = "TC_JU_10 - username không hợp lệ [{0}]")
    @ValueSource(strings = {"ab", "abcdefghijklmnopqrstu", "user name", "user@name", "tên_có_dấu"})
    @NullAndEmptySource
    @DisplayName("TC_JU_10 - Username sai định dạng/độ dài ném IllegalArgumentException")
    void register_invalidUsername_throws(String username) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, "ok@mail.com", "Pass123", "Pass123"));
    }

    @ParameterizedTest(name = "TC_JU_11 - username hợp lệ ở biên [{0}]")
    @ValueSource(strings = {"abc", "abcdefghijklmnopqrst", "User_01"})
    @DisplayName("TC_JU_11 - Username hợp lệ ở biên 3 và 20 ký tự")
    void register_usernameBoundaryValid_ok(String username) {
        assertDoesNotThrow(() -> authService.register(username, username + "@mail.com", "Pass123", "Pass123"));
    }

    @Test
    @DisplayName("TC_JU_12 - Username trùng (không phân biệt hoa/thường) bị từ chối")
    void register_duplicateUsernameIgnoreCase_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ADMIN", "other@mail.com", "Pass123", "Pass123"));
    }

    @ParameterizedTest(name = "TC_JU_13 - email sai định dạng [{0}]")
    @ValueSource(strings = {"plainaddress", "a@b", "a b@mail.com", "@mail.com", "a@@mail.com"})
    @NullAndEmptySource
    @DisplayName("TC_JU_13 - Email sai định dạng ném IllegalArgumentException")
    void register_invalidEmail_throws(String email) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validuser", email, "Pass123", "Pass123"));
    }

    @Test
    @DisplayName("TC_JU_14 - Email trùng (không phân biệt hoa/thường) bị từ chối")
    void register_duplicateEmailIgnoreCase_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validuser", "ADMIN@coursehub.local", "Pass123", "Pass123"));
    }

    @Test
    @DisplayName("TC_JU_15 - Mật khẩu yếu bị từ chối khi đăng ký")
    void register_weakPassword_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validuser", "ok@mail.com", "abcdef", "abcdef"));
    }

    @Test
    @DisplayName("TC_JU_16 - confirmPassword không khớp bị từ chối")
    void register_confirmMismatch_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validuser", "ok@mail.com", "Pass123", "Pass1234"));
    }
}
