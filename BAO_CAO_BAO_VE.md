# Bảng trình bày / bảo vệ — Course Hub Mini (SOF309)

## 1. Bảng tổng hợp theo mẫu của đề bài

| Báo cáo / Trình bày | JUnit | TestNG | Selenium |
| --- | --- | --- | --- |
| **Testcase** | 41 TC trong `testcase.md` (mục 2): Auth 17 (TC_JU_01–16 và 04b), Course 15 (TC_JU_17–31), Tuition 9 (TC_JU_32–40) | 18 TC (mục 3), trong đó **7 TC `smoke`** (NG_01, 02, 03, 06, 09, 11, 12) | 13 TC UI (mục 4): Đăng ký 3, Đăng nhập/Đăng xuất 4, CRUD + Tìm kiếm khóa học 6 |
| **Các class đã code** | `AuthServiceTest`, `CourseServiceTest`, `TuitionServiceTest` | `LoginServletTestNG`, `RegisterServletTestNG`, `LogoutServletTestNG`, `CourseServletTestNG` + `testng.xml`, `testng-smoke.xml` | `LoginPage`, `RegisterPage`, `CoursePage`, `BasePage` + `LoginSeleniumTest`, `RegisterSeleniumTest`, `CourseSeleniumTest`, `BaseSeleniumTest` |
| **Kết quả & Report** | `mvn test -Pjunit` → 119 lần chạy: 117 đạt, 2 Fail (TC_JU_35). Báo cáo: `target/surefire-reports/` | `mvn test -Ptestng` → 18 chạy: 17 Pass, 1 Fail (TC_NG_12). `-Dgroups=smoke` → 7 chạy: 6 Pass, 1 Fail. Báo cáo: `target/surefire-reports/index.html`, `emailable-report.html` | `mvn test -Pselenium` → **bạn cần chạy và điền kết quả**. Dự kiến Fail: TC_SE_11. Báo cáo: `target/extent-reports/ExtentReport.html` + `target/screenshots/` |

## 2. Bug tìm được (đối chiếu `BUSINESS_RULES.md`)

| # | Quy tắc | Nguyên nhân trong code | Bằng chứng |
| --- | --- | --- | --- |
| 1 | BR-TUITION-03 | `TuitionService`: `if (subtotal >= 2_000_000)` thay vì `afterBulk` | TC_JU_35: 700.000×3 HV + EARLY20 → mong đợi 1.890.000, thực tế 1.512.000 |
| 2 | BR-COURSE-01 | `CourseServlet.doPost` thiếu kiểm tra đăng nhập | TC_NG_12: không redirect `/login`, vẫn gọi `delete(1)` |
| 3 | BR-COURSE-07 | `courses.jsp`: `<input id="course-id" name="courseId">`, servlet đọc `id` | TC_SE_11: Sửa → Lưu bị tạo mới và báo trùng mã |

## 3. Lệnh chạy

```
mvn test -Pjunit                                  # JUnit 5
mvn test -Ptestng                                 # TestNG toàn bộ (testng.xml)
mvn test -Ptestng -Dgroups=smoke                  # chỉ group smoke
mvn test -Ptestng -Dtestng.suite=testng-smoke.xml # smoke qua file XML riêng
mvn test -Pselenium                               # Selenium (tự bật AppServer nếu chưa chạy; cần Chrome)
mvn test -Pselenium -Dheadless=false              # xem trình duyệt khi chạy local
```

## 4. Giải thích từng yêu cầu (để trả lời bảo vệ)

- **Y1 – `testcase.md`:** Mỗi dòng ứng với một method test, đặt tên theo quy tắc `BR-*`. Dùng phân vùng tương đương (nhóm giá trị cùng hành vi) và giá trị biên (sát hai phía của ngưỡng), thêm negative test (null, rỗng, trùng, chưa đăng nhập).
- **Y2 – JUnit/TestNG/Selenium:**
  - *JUnit 5* kiểm thử logic nghiệp vụ thuần trong tầng Service, nhanh, không cần server.
  - *TestNG + Mockito* kiểm thử Servlet mà không cần Tomcat: giả lập request/response/session rồi `verify` xem servlet forward/redirect/gọi service đúng không. `groups` cho phép chọn chạy nhanh nhóm `smoke`.
  - *Selenium POM* điều khiển trình duyệt thật; mỗi trang là một class (Page Object) chứa locator + thao tác, test chỉ gọi hàm nghiệp vụ nên dễ bảo trì.
- **Y3 – Report:** Surefire/TestNG HTML (JUnit, TestNG), Extent Report + screenshot (Selenium).
- **Y4 – CI/CD:** `.github/workflows/ci.yml` chạy khi push/PR, có chạy riêng `smoke`, upload report/screenshot lên Artifacts.
- **Y5 – `AI_EVIDENCE.md`:** Test Plan + 5 giai đoạn dùng AI + danh sách bug.

## 5. Việc bạn cần làm trước khi nộp

1. Chạy `mvn test -Pselenium` trên máy có Chrome, cập nhật cột **Actual/Trạng thái** của TC_SE_01–13 trong `testcase.md` và chụp ảnh báo cáo.
2. Push lên GitHub, kiểm tra tab Actions + Artifacts, chụp màn hình để minh chứng.
3. Bổ sung prompt/ảnh hội thoại AI của riêng bạn vào `AI_EVIDENCE.md`.
4. Đóng gói `<TenSV>_<MSSV>_SOF309_Assignment.zip`.
