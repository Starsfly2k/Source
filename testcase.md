# Danh sách Test Case — Course Hub Mini (SOF309)

## 1. Bảng tổng hợp

| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **41** TC (119 lần chạy do `@ParameterizedTest`) | Chạy thật: 117 lần đạt, 2 lần Fail (TC_JU_35) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **18** TC (7 TC thuộc `smoke`) | Chạy thật: 17 Pass, 1 Fail (TC_NG_12) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **13** TC | Chưa chạy được ở môi trường soạn thảo (cần Chrome) – chạy lại trên máy bạn/CI rồi cập nhật cột Trạng thái |
| **Tổng cộng** | **≥ 28** | **72** | |

**Quy ước:** một dòng `TC_xx` = một method test. Với `@ParameterizedTest`, một TC gồm nhiều bộ dữ liệu (ghi trong cột Input).

**Bug phát hiện (so với `BUSINESS_RULES.md`):**

| Bug | Quy tắc vi phạm | Vị trí | TC phát hiện |
| :--- | :--- | :--- | :--- |
| #1 | BR-TUITION-03 (EARLY20 phải xét ngưỡng trên `afterBulk`) | `TuitionService.calculateTuition` (so sánh `subtotal`) | TC_JU_35 |
| #2 | BR-COURSE-01 (cả GET và POST `/courses` phải kiểm tra đăng nhập) | `CourseServlet.doPost` thiếu `isAuthenticated` | TC_NG_12 |
| #3 | BR-COURSE-07 (bấm Sửa rồi Lưu phải cập nhật đúng bản ghi) | `courses.jsp`: hidden input `name="courseId"` nhưng servlet đọc `id` | TC_SE_11 (+ TC_NG_16 chứng minh servlet xử lý đúng khi nhận `id`) |

---

## 2. JUnit 5 Test Cases (`AuthService`, `CourseService`, `TuitionService`)

Lớp test: `AuthServiceTest` (TC_JU_01–16 và 04b), `CourseServiceTest` (TC_JU_17–31), `TuitionServiceTest` (TC_JU_32–40). Lệnh chạy: `mvn test -Pjunit`.

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công (AuthService) | `login("admin","Admin123")` | Trả về `User` `role=ADMIN`, `active=true` | Đúng như Expected | ✅ Pass |
| TC_JU_02 | Username không phân biệt hoa/thường, có trim | `login("  ADMIN  ","Admin123")` | Trả về user `admin` | Đúng như Expected | ✅ Pass |
| TC_JU_03 | Sai thông tin đăng nhập trả về null (EP, 3 giá trị) | `admin/admin123`, `admin/WrongPass1`, `ghost/Admin123` | `null` | Đúng như Expected | ✅ Pass |
| TC_JU_04 | Username null / rỗng / chỉ khoảng trắng | `login(null, ...)`, `login("", ...)`, `login("   ", ...)` | `null` | Đúng như Expected | ✅ Pass |
| TC_JU_04b | Password null / rỗng | `login("admin", null)`, `login("admin", "")` | `null` | Đúng như Expected | ✅ Pass |
| TC_JU_05 | Tài khoản bị khóa | `login("locked","Locked123")` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Đúng như Expected | ✅ Pass |
| TC_JU_06 | Tài khoản khóa nhưng sai mật khẩu | `login("locked","SaiMatKhau1")` | `null` (không ném lỗi) | Đúng như Expected | ✅ Pass |
| TC_JU_07 | `isValidPassword` biên 6..32 + thiếu chữ/số + khoảng trắng (7 giá trị) | 5, 6, 32, 33 ký tự; chỉ chữ; chỉ số; có khoảng trắng | false/true/true/false/false/false/false | Đúng như Expected | ✅ Pass |
| TC_JU_08 | `isValidPassword(null)` | `null` | `false` | Đúng như Expected | ✅ Pass |
| TC_JU_09 | Đăng ký thành công | `register("newuser","new@mail.com","Pass123","Pass123")` | `id=4`, `role=USER`, `active=true`, đăng nhập lại được | Đúng như Expected | ✅ Pass |
| TC_JU_10 | Username sai định dạng/độ dài (8 giá trị) | `ab`, 21 ký tự, `user name`, `user@name`, `tên_có_dấu`, null, rỗng | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_11 | Username hợp lệ ở biên 3 và 20 ký tự | `abc`, `abcdefghijklmnopqrst`, `User_01` | Đăng ký thành công | Đúng như Expected | ✅ Pass |
| TC_JU_12 | Username trùng không phân biệt hoa/thường | `register("ADMIN",...)` | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_13 | Email sai định dạng (7 giá trị) | `plainaddress`, `a@b`, `a b@mail.com`, `@mail.com`, `a@@mail.com`, null, rỗng | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_14 | Email trùng không phân biệt hoa/thường | `ADMIN@coursehub.local` | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_15 | Mật khẩu yếu khi đăng ký | `abcdef` (thiếu chữ số) | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_16 | Xác nhận mật khẩu không khớp | `Pass123` vs `Pass1234` | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_17 | `findAll` trả về dữ liệu seed | Không có | 5 khóa học | Đúng như Expected | ✅ Pass |
| TC_JU_18 | Tạo khóa học hợp lệ, chuẩn hóa code | `create("  cs-100 ","  Khóa học mới  ",1000000,10,"  Beginner ")` | `id=6`, code `CS-100`, name/level đã trim, tổng 6 khóa | Đúng như Expected | ✅ Pass |
| TC_JU_19 | Mã khóa học sai định dạng (8 giá trị) | `AB`, 16 ký tự, `CS_001`, `CS 001`, `CS@01`, `MÃ-001`, null, rỗng | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_20 | Mã hợp lệ ở biên 3 và 15 ký tự | `ABC`, `ABCDEFGHIJKLMNO`, `a1-` | Tạo thành công | Đúng như Expected | ✅ Pass |
| TC_JU_21 | Mã trùng không phân biệt hoa/thường khi tạo | `cs-001` | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_22 | Biên độ dài tên (2..100) | Tên dài 1, 2, 100, 101 ký tự | false/true/true/false | Đúng như Expected | ✅ Pass |
| TC_JU_23 | Biên học phí (0, 50.000.000] | -1, 0, 0.01, 1, 50.000.000, 50.000.001 | false/false/true/true/true/false | Đúng như Expected | ✅ Pass |
| TC_JU_24 | Biên số chỗ [0, 200] (0 hợp lệ) | -1, 0, 1, 200, 201 | false/true/true/true/false | Đúng như Expected | ✅ Pass |
| TC_JU_25 | Biên độ dài trình độ (1..50) | Level dài 0, 1, 50, 51 ký tự | false/true/true/false | Đúng như Expected | ✅ Pass |
| TC_JU_26 | Cập nhật giữ nguyên code của chính bản ghi | `update(1,"CS-001","Java 21 Nâng cao",...)` | Cập nhật đúng ID 1, vẫn 5 khóa học | Đúng như Expected | ✅ Pass |
| TC_JU_27 | Cập nhật sang code của khóa khác | `update(1,"CS-002",...)` | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_28 | update/delete ID không tồn tại | `update(999,...)`, `delete(999)` | `IllegalArgumentException("Không tìm thấy khóa học với ID: 999")` | Đúng như Expected | ✅ Pass |
| TC_JU_29 | Xóa khóa học tồn tại | `delete(3)` | `findById(3)==null`, còn 4 khóa | Đúng như Expected | ✅ Pass |
| TC_JU_30 | Tìm kiếm theo code/name/level (6 giá trị) | `CS-001`, `cs-00`, `selenium`, `ADVANCED`, `beginner`, `khongtontai` | 1 / 5 / 1 / 2 / 2 / 0 kết quả | Đúng như Expected | ✅ Pass |
| TC_JU_31 | Keyword null / rỗng / khoảng trắng | `null`, `""`, `"   "` | Trả về toàn bộ 5 khóa học | Đúng như Expected | ✅ Pass |
| TC_JU_32 | Giảm giá theo số lượng học viên (6 giá trị) | base 1.000.000; students 1,2,3,5,6,10 | 1.000.000 / 2.000.000 / 2.700.000 / 4.500.000 / 5.100.000 / 8.500.000 | Đúng như Expected | ✅ Pass |
| TC_JU_33 | Đầu vào không hợp lệ (4 giá trị) | base 0, -100; students 0, -3 | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_34 | EARLY20: áp dụng, trần 800.000, biên 2.000.000 | (3.000.000,1) (5.000.000,1) (2.000.000,1) (1.999.999,1) | 2.400.000 / 4.200.000 / 1.600.000 / 1.999.999 | Đúng như Expected | ✅ Pass |
| TC_JU_35 | **EARLY20 xét ngưỡng 2.000.000 trên `afterBulk` (không phải subtotal)** | (700.000, 3 HV) (380.000, 6 HV) (400.000, 6 HV) | 1.890.000 / 1.938.000 / 1.632.000 | (700.000,3) trả **1.512.000**; (380.000,6) trả **1.550.400**; ca thứ 3 đúng → **2/3 ca Fail** (Bug #1) | ❌ Fail |
| TC_JU_36 | ALUMNI10: áp dụng, trần 300.000, biên 1.000.000 | (1.000.000,1) (999.999,1) (5.000.000,1) (400.000,3) (300.000,3) | 900.000 / 999.999 / 4.700.000 / 972.000 / 810.000 | Đúng như Expected | ✅ Pass |
| TC_JU_37 | Mã học bổng được trim + không phân biệt hoa/thường | `"  early20 "`, `"alumni10"` | 2.400.000 / 900.000 | Đúng như Expected | ✅ Pass |
| TC_JU_38 | Mã học bổng null / rỗng / khoảng trắng | `null`, `""`, `"   "` | Không giảm thêm (3.000.000) | Đúng như Expected | ✅ Pass |
| TC_JU_39 | Mã học bổng không hợp lệ (4 giá trị) | `INVALID`, `EARLY30`, `ALUMNI`, `EARLY-20` | Ném `IllegalArgumentException` | Đúng như Expected | ✅ Pass |
| TC_JU_40 | Làm tròn hàng đơn vị | base 333.333, 3 HV, không mã | 899.999 (từ 899.999,1) | Đúng như Expected | ✅ Pass |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `CourseServlet`)

Lớp test: `LoginServletTestNG`, `RegisterServletTestNG`, `LogoutServletTestNG`, `CourseServletTestNG` (mock bằng Mockito). Lệnh chạy: `mvn test -Ptestng` và `mvn test -Ptestng -Dgroups=smoke`.

| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `getSession(false)=null` | Forward `/WEB-INF/views/login.jsp`, không redirect | Đúng như Expected | ✅ Pass |
| TC_NG_02 | `smoke` | `LoginServlet.doGet` khi đã đăng nhập | session có `currentUser` | Redirect `<ctx>/courses`, không forward | Đúng như Expected | ✅ Pass |
| TC_NG_03 | `smoke` | `LoginServlet.doPost` đăng nhập hợp lệ | `authService.login` trả `User` | `session.setAttribute("currentUser", user)` + redirect `/courses` | Đúng như Expected | ✅ Pass |
| TC_NG_04 | `regression` | `LoginServlet.doPost` sai mật khẩu | `login` trả `null` | Set `error`, forward `login.jsp`, không tạo session | Đúng như Expected | ✅ Pass |
| TC_NG_05 | `regression` | `LoginServlet.doPost` tài khoản khóa | `login` ném `IllegalStateException` | Set `error="Tài khoản đã bị khóa"`, forward `login.jsp` | Đúng như Expected | ✅ Pass |
| TC_NG_06 | `smoke` | `RegisterServlet.doPost` hợp lệ | `register` thành công | Set `success`, forward `login.jsp` | Đúng như Expected | ✅ Pass |
| TC_NG_07 | `regression` | `RegisterServlet.doPost` dữ liệu sai | `register` ném `IllegalArgumentException` | Set `error`, giữ `username`/`email`, forward `register.jsp` | Đúng như Expected | ✅ Pass |
| TC_NG_08 | `regression` | `RegisterServlet.doGet` | Không có | Forward `register.jsp` | Đúng như Expected | ✅ Pass |
| TC_NG_09 | `smoke` | `LogoutServlet.doGet` có session | `getSession(false)` trả session | `session.invalidate()` + redirect `/login` | Đúng như Expected | ✅ Pass |
| TC_NG_10 | `regression` | `LogoutServlet.doPost` không có session | `getSession(false)=null` | Không lỗi (không NPE), vẫn redirect `/login` | Đúng như Expected | ✅ Pass |
| TC_NG_11 | `smoke` | `CourseServlet.doGet` chưa đăng nhập | `getSession(false)=null` | Redirect `/login`, không gọi `CourseService` | Đúng như Expected | ✅ Pass |
| TC_NG_12 | `smoke` | **`CourseServlet.doPost` chưa đăng nhập** | `session=null`, `action=delete`, `id=1` | Redirect `/login`; **không** gọi `create/update/delete` | Không có `sendRedirect`; servlet vẫn chạy tiếp và gọi `delete(1)` → **Fail** (Bug #2) | ❌ Fail |
| TC_NG_13 | `regression` | `CourseServlet.doGet` đã đăng nhập, không keyword | session hợp lệ | Gọi `findAll()`, set `courses`, forward `courses.jsp` | Đúng như Expected | ✅ Pass |
| TC_NG_14 | `regression` | `CourseServlet.doGet` có keyword | `keyword=selenium` | Gọi `search("selenium")`, không gọi `findAll()` | Đúng như Expected | ✅ Pass |
| TC_NG_15 | `regression` | `CourseServlet.doPost` không có `id` | `code,name,tuition,slots,level` hợp lệ | Gọi `create(...)`, set `success` | Đúng như Expected | ✅ Pass |
| TC_NG_16 | `regression` | `CourseServlet.doPost` có `id=2` | `id=2` + dữ liệu hợp lệ | Gọi `update(2,...)`, không gọi `create` | Đúng như Expected | ✅ Pass |
| TC_NG_17 | `regression` | `CourseServlet.doPost` học phí không phải số | `tuition=abc` | Set `error="Học phí và số chỗ phải là số hợp lệ"`, không gọi service | Đúng như Expected | ✅ Pass |
| TC_NG_18 | `regression` | `CourseServlet.doPost` action=delete | `action=delete`, `id=3` | Gọi `delete(3)`, set `success="Đã xóa khóa học thành công"` | Đúng như Expected | ✅ Pass |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `courses.jsp`)

Lớp test: `RegisterSeleniumTest` (SE_01–03), `LoginSeleniumTest` (SE_04–07), `CourseSeleniumTest` (SE_08–13). Page Object: `LoginPage`, `RegisterPage`, `CoursePage`. Lệnh chạy: `mvn test -Pselenium`.

> ⚠️ Các TC này **chưa được chạy** khi soạn (môi trường soạn không có Chrome). Cột Actual ghi **kết quả dự kiến** suy ra từ code; hãy chạy `mvn test -Pselenium` rồi thay bằng kết quả thực tế (`Pass`/`Fail`) và đính kèm screenshot trong `target/screenshots/`.

| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công | Mở `/register` → nhập username/email duy nhất + `Pass1234` ×2 → `#btn-register` → đăng nhập bằng tài khoản mới | Về `login.jsp` có `#success-msg` "Đăng ký thành công"; đăng nhập được | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_02 | Đăng ký sai xác nhận mật khẩu | Nhập `Pass1234` / `Khac1234` → `#btn-register` | `#error-msg` có "Xác nhận mật khẩu"; giữ lại username, email | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_03 | Đăng ký trùng username (không phân biệt hoa/thường) | Username `ADMIN` + dữ liệu hợp lệ khác → `#btn-register` | `#error-msg` có "đã tồn tại" | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_04 | Đăng nhập thành công | `admin` / `Admin123` → `#btn-login` | URL chứa `/courses`, `#welcome-user` có "admin" | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_05 | Đăng nhập sai mật khẩu | `admin` / `SaiMatKhau9` → `#btn-login` | `#error-msg` hiển thị, URL vẫn `/login` | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_06 | Đăng nhập tài khoản bị khóa | `locked` / `Locked123` → `#btn-login` | `#error-msg` có "khóa" | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_07 | Đăng xuất rồi vào lại `/courses` | Đăng nhập → `#btn-logout` → mở `/courses` | Về `/login` cả hai lần | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_08 | Chưa đăng nhập truy cập `/courses` | Mở thẳng `/courses` | Chuyển hướng về `/login` | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_09 | Thêm khóa học hợp lệ | Đăng nhập → điền `CS-<6 số>` / tên / 1500000 / 20 / Beginner → `#btn-save` | `#success-msg` "Thêm khóa học mới thành công"; bảng +1 dòng | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_10 | Thêm khóa học trùng mã | Điền `cs-001` + dữ liệu hợp lệ → `#btn-save` | `#error-msg` có "đã tồn tại"; bảng không đổi | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_11 | **Sửa khóa học cập nhật đúng bản ghi** | Thêm khóa mới → `#btn-edit-{id}` → đổi tên → `#btn-save` | `#course-id` được điền; `#success-msg` "Cập nhật khóa học thành công"; cùng ID, tên mới, số dòng không đổi | Dự kiến **Fail** (Bug #3): form gửi `courseId` nên servlet tạo mới → báo trùng mã | ⏳ Chưa chạy |
| TC_SE_12 | Xóa khóa học | Thêm khóa mới → bấm nút Xóa của dòng đó | `#success-msg` "Đã xóa khóa học thành công"; dòng biến mất | Dự kiến Pass | ⏳ Chưa chạy |
| TC_SE_13 | Tìm kiếm khóa học | Tìm `CS-001` → tìm `khongtontai` → tìm rỗng | 1 dòng → 0 dòng → ≥ 5 dòng | Dự kiến Pass | ⏳ Chưa chạy |
