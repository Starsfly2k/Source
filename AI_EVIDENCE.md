# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)

- **Mục tiêu:** Kiểm chứng ứng dụng Course Hub Mini có đúng đặc tả `BUSINESS_RULES.md` hay không; phát hiện và ghi nhận các sai khác (bug) bằng test tự động ở 3 tầng: Service, Servlet, giao diện (UI).
- **Phạm vi kiểm thử:** `AuthService`, `CourseService`, `TuitionService` (JUnit 5); `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `CourseServlet` (TestNG + Mockito); Luồng E2E `login.jsp`, `register.jsp`, `courses.jsp` (Selenium POM).
  - **Ngoài phạm vi:** `DataStore` (kiểm thử gián tiếp qua Service), hiệu năng, bảo mật nâng cao (XSS/CSRF), tương thích nhiều trình duyệt (chỉ Chrome).
- **Công cụ & môi trường:** Java 17, Maven 3.9+, Embedded Tomcat 10.1, JUnit 5.11, TestNG 7.10, Mockito 5.14, Selenium 4.27 + Chrome/Headless Chrome, ExtentReports 5.1, GitHub Actions.
- **Kỹ thuật thiết kế test:** Phân vùng tương đương (EP), phân tích giá trị biên (BVA) cho mật khẩu 6–32, username 3–20, mã khóa học 3–15, tên 2–100, học phí (0; 50.000.000], số chỗ [0; 200], ngưỡng học bổng 2.000.000 / 1.000.000 và các trần 800.000 / 300.000; negative test (null, rỗng, khoảng trắng, sai định dạng, trùng dữ liệu, chưa đăng nhập).
- **Chiến lược dữ liệu test:**
  - Service: `DataStore.getInstance().reset()` trước mỗi test để dữ liệu seed luôn sạch (3 user, 5 khóa học).
  - Servlet: mock `HttpServletRequest/Response/Session/RequestDispatcher` và mock `AuthService/CourseService`, không cần chạy Tomcat.
  - Selenium: dữ liệu động gắn timestamp (`qa_<6 số>`, `CS-<6 số>`) trong `TestData`, mỗi test dùng một trình duyệt mới và tự đăng nhập => chạy lại nhiều lần không bị trùng dữ liệu trên RAM của `AppServer`.
- **Tiêu chí Pass/Fail:** Test **Pass** khi kết quả thực tế khớp `BUSINESS_RULES.md`. Test **Fail** do hành vi ứng dụng sai đặc tả được ghi nhận là **bug** (không sửa code DEV, chỉ báo cáo). Đạt yêu cầu khi có ≥ 28 TC (JUnit ≥ 12, TestNG ≥ 8 với ≥ 3 `smoke`, Selenium ≥ 8), có báo cáo cho cả 3 bộ test và pipeline CI chạy + upload báo cáo.
- **Rủi ro & giả định:** Selenium cần Chrome; AppServer lưu dữ liệu trên RAM nên mọi thay đổi mất khi khởi động lại; 3 lỗi cố ý trong code DEV nên một số test Fail là **đúng kỳ vọng**.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

> Phần này mô tả quá trình thực tế đã dùng AI (Claude) để làm bài. Trước khi nộp, bạn hãy đọc lại, bổ sung prompt/ảnh chụp màn hình hội thoại của chính bạn và chỉnh sửa theo trải nghiệm thật để trả lời bảo vệ.

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:** Gửi toàn bộ repo (đặc biệt `BUSINESS_RULES.md` làm ngữ cảnh RAG, cùng mã nguồn `src/main/`) kèm yêu cầu: *"Giúp tôi làm theo yêu cầu README"* — tức thiết kế ≥ 28 Test Case áp dụng phân vùng tương đương, giá trị biên, negative test, chia rõ JUnit / TestNG / Selenium và ghi vào `testcase.md`.
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - *AI làm tốt:* Đọc từng quy tắc `BR-*` rồi sinh test theo biên (5/6/32/33 ký tự mật khẩu, 0/50.000.000/50.000.001 học phí, 1.999.999/2.000.000 ngưỡng học bổng…), đặt ID `TC_JU/NG/SE` bám theo từng quy tắc; tổng cộng 72 TC (41 JUnit, 18 TestNG, 13 Selenium).
  - *Điểm cần rà soát/sửa:* Với `EARLY20`, AI chọn **bộ dữ liệu "phân biệt"** (subtotal ≥ 2.000.000 nhưng `afterBulk` < 2.000.000, ví dụ 700.000 × 3 HV) để test có thể lộ lỗi thay vì chỉ dùng ca dễ; người học cần tự kiểm tra lại số liệu kỳ vọng bằng tay (ví dụ 700.000 × 3 × 0,9 = 1.890.000). Cột Actual chỉ ghi kết quả đã chạy thật (JUnit/TestNG); các TC Selenium ghi rõ là "dự kiến" cho đến khi chạy.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:** *"Viết JUnit 5 cho `AuthService`, `CourseService`, `TuitionService`: có case hợp lệ, không hợp lệ và giá trị biên; dùng `@ParameterizedTest`, `@BeforeEach` gọi `DataStore.getInstance().reset()`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Sinh 3 lớp `AuthServiceTest`, `CourseServiceTest`, `TuitionServiceTest` (41 TC, 119 lần chạy nhờ `@CsvSource`, `@ValueSource`, `@NullAndEmptySource`).
  - Đã chạy thật bằng JUnit Platform: **117 đạt, 2 Fail** (cùng nằm trong TC_JU_35 → Bug #1).
  - Hiệu chỉnh: đảm bảo mỗi test độc lập (reset dữ liệu), dùng `assertEquals` với thông báo lỗi cụ thể cho các thông báo có trong đặc tả (`"Tài khoản đã bị khóa"`, `"Không tìm thấy khóa học với ID: 999"`), tránh `assertThrows` chung chung ở chỗ đặc tả quy định rõ kiểu ngoại lệ.

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:** *"Viết TestNG cho `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `CourseServlet` bằng cách mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`; gắn `groups = {\"smoke\",\"regression\"}`, ít nhất 3 TC `smoke`, cấu hình `testng.xml`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Sinh 4 lớp `*ServletTestNG` (18 TC, 7 TC `smoke`) và thêm `testng-smoke.xml` để chạy riêng group `smoke`.
  - Chạy thật: **17 Pass, 1 Fail** (TC_NG_12, Bug #2); riêng `smoke`: 7 chạy, 6 Pass, 1 Fail.
  - **Debug stack trace:** lần biên dịch đầu báo `cannot find symbol: method verifyNoInteractions(...)` vì phiên bản Mockito dùng để chạy thử cũ hơn `5.14.2` trong `pom.xml`; đã đổi sang `verifyNoMoreInteractions(...)` (tương thích mọi phiên bản Mockito). Một lỗi khác `Couldn't find resource: jquery.min.js` chỉ do thiếu tài nguyên báo cáo mặc định của TestNG trong môi trường chạy thử, không phải lỗi test.

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:** *"Viết Selenium theo Page Object Model cho Đăng ký (≥2 TC), Đăng nhập (≥2 TC), CRUD + tìm kiếm khóa học (≥4 TC); dữ liệu động theo timestamp; xuất Extent Report và screenshot."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Sinh `BasePage`, `LoginPage`, `RegisterPage`, `CoursePage` (thư mục `pages/`), `BaseSeleniumTest` + 3 lớp test (`tests/`), `TestData`, `ScreenshotUtil`, `ExtentManager` (`utils/`); tổng 13 TC.
  - `BaseSeleniumTest` tự khởi động `AppServer` nếu chưa có server ở `baseUrl`, mở Chrome `--headless=new` (đặt `-Dheadless=false` để xem trình duyệt khi chạy local), chụp ảnh các bước quan trọng và khi test Fail, ghi vào `target/screenshots/` + `target/extent-reports/ExtentReport.html`.
  - Hiệu chỉnh: các hàm kiểm tra `#success-msg`/`#error-msg` dùng chờ tường minh (`WebDriverWait`) để không đọc nhầm DOM của trang cũ sau khi submit form.
  - **Lưu ý trung thực:** phần Selenium mới được kiểm tra biên dịch với API giả lập, **chưa chạy với Chrome thật** khi soạn; cần chạy `mvn test -Pselenium` trên máy/CI và dán ảnh báo cáo vào đây.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 — BR-TUITION-03:** `TuitionService.calculateTuition` kiểm tra ngưỡng EARLY20 trên `subtotal` thay vì `afterBulk`. Ví dụ 700.000 × 3 HV + `EARLY20`: kỳ vọng **1.890.000**, thực tế **1.512.000**; 380.000 × 6 HV: kỳ vọng **1.938.000**, thực tế **1.550.400** (TC_JU_35).
  2. **Bug #2 — BR-COURSE-01:** `CourseServlet.doPost` không kiểm tra đăng nhập, người chưa đăng nhập vẫn thêm/sửa/xóa được dữ liệu (không bị redirect về `/login`) (TC_NG_12).
  3. **Bug #3 — BR-COURSE-07:** `courses.jsp` đặt `name="courseId"` cho input ẩn `#course-id` trong khi servlet đọc tham số `id`, nên bấm Sửa → Lưu bị coi là thêm mới và báo trùng mã thay vì cập nhật (TC_SE_11; TC_NG_16 cho thấy servlet xử lý đúng nếu nhận được `id`).
- **CI/CD:** `.github/workflows/ci.yml` chạy 3 job (JUnit, TestNG kèm group `smoke`, Selenium kèm khởi chạy nền `AppServer` và Chrome headless) khi `push`/`pull_request`; mỗi job upload `target/surefire-reports/`, Extent Report và screenshot lên GitHub Actions Artifacts. Các bước test dùng `continue-on-error` vì 3 bug cố ý làm test Fail đúng kỳ vọng.
- **Quyết định tiếp thu khi AI Code Review:** không sửa code DEV (đúng quy tắc đề bài); giữ các test Fail làm bằng chứng bug; không dùng `Thread.sleep` mà dùng chờ tường minh.
