# Đặc tả Quy tắc Nghiệp vụ — Course Hub Mini (SOF309)

> **Lưu ý quan trọng:** Đây là tài liệu đặc tả nghiệp vụ chuẩn (Single Source of Truth). Sinh viên sử dụng tài liệu này làm ngữ cảnh (RAG) cho Gen AI để thiết kế Test Case và kiểm chứng hệ thống. Nếu hành vi thực tế của ứng dụng khác với tài liệu này, đó là **lỗi phần mềm (Bug)** cần ghi nhận trong báo cáo kiểm thử.

---

## 1. Xác thực & Đăng ký tài khoản (`AuthService`, `/login`, `/register`, `/logout`)

### 1.1. Đăng nhập (`BR-AUTH-01`, `BR-AUTH-02`)
- **BR-AUTH-01 (Xác thực thành công):**
  - Tài khoản hợp lệ phải tồn tại trong hệ thống (so sánh `username` không phân biệt hoa/thường sau khi `trim()`), khớp `password` (phân biệt hoa/thường) và có trạng thái `active = true`.
  - Khi đăng nhập thành công qua web (`/login`), hệ thống tạo `HttpSession`, lưu thuộc tính `currentUser` và chuyển hướng (`redirect`) sang `/courses`.
  - Nếu người dùng đã đăng nhập (`session.getAttribute("currentUser") != null`) mà truy cập `GET /login`, hệ thống chuyển hướng ngay sang `/courses`.
- **BR-AUTH-02 (Xác thực thất bại & Tài khoản bị khóa):**
  - Nếu `username` hoặc `password` rỗng/null, hoặc sai thông tin đăng nhập -> `AuthService.login(...)` trả về `null`; màn hình `/login` hiển thị thông báo lỗi tại `#error-msg`.
  - Nếu tài khoản đúng mật khẩu nhưng `active = false` -> `AuthService.login(...)` ném `IllegalStateException("Tài khoản đã bị khóa")`; màn hình `/login` hiển thị thông báo lỗi tại `#error-msg`.

### 1.2. Đăng ký tài khoản (`BR-AUTH-03`, `BR-AUTH-04`)
- **BR-AUTH-03 (Ràng buộc dữ liệu đầu vào):**
  - `username`: Sau khi `trim()`, phải khớp biểu thức `^[a-zA-Z0-9_]{3,20}$` (3–20 ký tự, chỉ gồm chữ cái, số, dấu gạch dưới) và **không được trùng** với tài khoản đã có (không phân biệt hoa/thường).
  - `email`: Sau khi `trim()`, phải đúng định dạng email (`^[^@\s]+@[^@\s]+\.[^@\s]+$`) và **không được trùng** (không phân biệt hoa/thường).
  - `password`: Phải thỏa mãn `isValidPassword(password)`:
    - Độ dài từ **6 đến 32 ký tự**.
    - Không chứa bất kỳ khoảng trắng nào.
    - Chứa ít nhất **1 chữ cái** và ít nhất **1 chữ số**.
  - `confirmPassword`: Phải khớp chính xác với `password`.
  - Mọi vi phạm đều ném `IllegalArgumentException` kèm thông báo tiếng Việt rõ ràng; trên UI `/register`, giữ lại giá trị `username`, `email` và hiển thị lỗi tại `#error-msg`.
- **BR-AUTH-04 (Đăng ký thành công):**
  - Tạo `User` mới với `role = "USER"`, `active = true`, ID tự tăng.
  - Trên UI `/register`, chuyển về trang `login.jsp` kèm thông báo thành công tại `#success-msg`.

### 1.3. Đăng xuất (`BR-AUTH-05`)
- **BR-AUTH-05:** Khi gọi `GET` hoặc `POST` tới `/logout`, nếu có `HttpSession` thì gọi `session.invalidate()`, sau đó chuyển hướng về `/login`.

---

## 2. Quản lý Khóa học (`CourseService`, `/courses`, `courses.jsp`)

### 2.1. Kiểm soát truy cập (`BR-COURSE-01`)
- **BR-COURSE-01:** Mọi thao tác `GET` và `POST` trên `/courses` **bắt buộc phải kiểm tra đăng nhập** (`session != null && session.getAttribute("currentUser") != null`). Nếu chưa đăng nhập, hệ thống phải chuyển hướng (`sendRedirect`) về `/login` và không thực hiện bất kỳ thao tác đọc/thêm/sửa/xóa dữ liệu nào.

### 2.2. Ràng buộc dữ liệu Khóa học (`BR-COURSE-02` – `BR-COURSE-06`)
Mọi thao tác `create(...)` và `update(id, ...)` đều phải kiểm tra đầy đủ các quy tắc sau (ném `IllegalArgumentException` nếu vi phạm):
- **BR-COURSE-02 (Mã khóa học `code`):**
  - Không được null/rỗng; sau khi `trim()` và chuẩn hóa chữ hoa (`toUpperCase()`), phải khớp `^[A-Z0-9-]{3,15}$`.
  - Không được trùng với khóa học khác (so sánh không phân biệt hoa/thường; khi `update` cho phép giữ nguyên `code` của chính bản ghi đang sửa).
- **BR-COURSE-03 (Tên khóa học `name`):**
  - Không được null/rỗng; sau khi `trim()`, độ dài phải từ **2 đến 100 ký tự**.
- **BR-COURSE-04 (Học phí `tuition`):**
  - Phải lớn hơn `0` (`tuition > 0`) và không vượt quá `50.000.000` (`tuition <= 50_000_000`).
- **BR-COURSE-05 (Số chỗ `slots`):**
  - Phải từ `0` đến `200` (`0 <= slots <= 200`). Giá trị `0` hợp lệ (biểu thị lớp đã đủ sĩ số).
- **BR-COURSE-06 (Trình độ `level`):**
  - Không được null/rỗng; sau khi `trim()`, độ dài không vượt quá **50 ký tự**.

### 2.3. Thao tác CRUD & Tìm kiếm (`BR-COURSE-07`, `BR-COURSE-08`)
- **BR-COURSE-07 (Sửa & Xóa theo ID):**
  - Khi `update(id, ...)` hoặc `delete(id)` với `id` không tồn tại -> ném `IllegalArgumentException("Không tìm thấy khóa học với ID: " + id)`.
  - Trên giao diện `courses.jsp`: Khi bấm nút **Sửa** (`#btn-edit-{id}`), form điền đầy đủ thông tin khóa học đó (bao gồm `#course-id`). Khi bấm **Lưu khóa học** (`#btn-save`), hệ thống phải **cập nhật** đúng bản ghi có ID tương ứng (không tạo mới hay báo lỗi trùng mã) và hiển thị thông báo thành công tại `#success-msg`.
- **BR-COURSE-08 (Tìm kiếm):**
  - `CourseService.search(keyword)`: Nếu `keyword` null hoặc rỗng sau `trim()` -> trả về toàn bộ danh sách. Ngược lại, tìm không phân biệt hoa/thường theo `code`, `name`, hoặc `level`.

---

## 3. Tính Học phí & Học bổng (`TuitionService.calculateTuition`)

Hàm `calculateTuition(double baseTuition, int students, String scholarshipCode)` tính tổng học phí phải trả theo đúng thứ tự sau:

- **BR-TUITION-01 (Kiểm tra đầu vào):**
  - `baseTuition` phải `> 0`; `students` phải `>= 1`. Nếu vi phạm, ném `IllegalArgumentException`.
- **BR-TUITION-02 (Giảm giá theo số lượng học viên đăng ký — Bulk Discount):**
  - `subtotal = baseTuition * students`.
  - Bậc số lượng:
    - `1 – 2` học viên: giảm **0%**.
    - `3 – 5` học viên: giảm **10%**.
    - `>= 6` học viên: giảm **15%**.
  - `afterBulk = subtotal * (1 - bulkDiscountRate)`.
- **BR-TUITION-03 (Mã học bổng — Scholarship Code & Trần tối đa):**
  - Nếu `scholarshipCode` là `null` hoặc rỗng (sau `trim()`): không áp dụng thêm giảm giá (`finalTotal = afterBulk`).
  - Chuẩn hóa `scholarshipCode` bằng `trim().toUpperCase()`:
    - **`EARLY20`**: Giảm thêm **20%** trên `afterBulk` nếu **`afterBulk >= 2.000.000`** (`2_000_000`). Mức giảm từ mã này bị giới hạn tối đa **`800.000`** (`MAX_CAP = 800_000`). Nếu `afterBulk < 2.000.000` thì không giảm thêm (không ném lỗi).
    - **`ALUMNI10`**: Giảm thêm **10%** trên `afterBulk` nếu **`afterBulk >= 1.000.000`** (`1_000_000`). Mức giảm từ mã này bị giới hạn tối đa **`300.000`** (`MAX_CAP = 300_000`). Nếu `afterBulk < 1.000.000` thì không giảm thêm (không ném lỗi).
    - **Mã khác:** Ném `IllegalArgumentException("Mã học bổng không hợp lệ")`.
- **BR-TUITION-04 (Làm tròn kết quả):**
  - Kết quả trả về được làm tròn đến hàng đơn vị (`Math.round(finalTotal)`).
