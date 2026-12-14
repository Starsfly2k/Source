package com.demo.selenium.tests;

import com.demo.selenium.pages.CoursePage;
import com.demo.selenium.utils.TestData;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/** E2E UI: CRUD + Tìm kiếm khóa học (/courses) - BR-COURSE-01, BR-COURSE-02, BR-COURSE-07, BR-COURSE-08. */
public class CourseSeleniumTest extends BaseSeleniumTest {

    @Test(groups = "selenium", description = "TC_SE_08 - Chưa đăng nhập truy cập /courses bị chuyển về /login")
    public void courses_unauthenticated_redirectsToLogin() {
        driver.get(BASE_URL + "/courses");

        assertTrue(driver.getCurrentUrl().contains("/login"), driver.getCurrentUrl());
        step("Chưa đăng nhập -> bị chuyển về /login");
    }

    @Test(groups = "selenium", description = "TC_SE_09 - Thêm mới khóa học hợp lệ")
    public void course_create_valid_appearsInTable() {
        CoursePage courses = loginAsAdmin();
        int before = courses.getRowCount();
        String code = TestData.uniqueCourseCode();

        courses.addCourse(code, "Khóa học tự động " + code, "1500000", "20", "Beginner");

        assertTrue(courses.isSuccessDisplayed(), "Phải hiển thị #success-msg");
        assertTrue(courses.getSuccessMessage().contains("Thêm khóa học mới thành công"), courses.getSuccessMessage());
        assertTrue(courses.hasCourse(code), "Dòng khóa học mới phải xuất hiện trong bảng");
        assertEquals(courses.getRowCount(), before + 1);
        step("Đã thêm khóa học " + code);
    }

    @Test(groups = "selenium", description = "TC_SE_10 - Thêm khóa học trùng mã CS-001 bị từ chối")
    public void course_create_duplicateCode_showsError() {
        CoursePage courses = loginAsAdmin();
        int before = courses.getRowCount();

        courses.addCourse("cs-001", "Tên khác", "1000000", "10", "Beginner");

        assertTrue(courses.isErrorDisplayed(), "Phải hiển thị #error-msg");
        assertTrue(courses.getErrorMessage().contains("đã tồn tại"), courses.getErrorMessage());
        assertEquals(courses.getRowCount(), before, "Không được thêm bản ghi mới");
        step("Báo lỗi trùng mã khóa học");
    }

    @Test(groups = "selenium", description = "TC_SE_11 - Sửa khóa học cập nhật đúng bản ghi (không tạo mới / không báo trùng mã)")
    public void course_edit_updatesSameRecord() {
        CoursePage courses = loginAsAdmin();
        String code = TestData.uniqueCourseCode();
        courses.addCourse(code, "Tên ban đầu", "1200000", "15", "Intermediate");
        assertTrue(courses.hasCourse(code));
        String idBefore = courses.getCourseId(code);
        int rowsBefore = courses.getRowCount();

        courses.clickEdit(code);
        assertEquals(courses.getCourseIdFieldValue(), idBefore, "Form sửa phải điền #course-id của bản ghi");
        assertEquals(courses.getCodeFieldValue(), code);
        step("Bấm Sửa: form được điền sẵn dữ liệu");

        courses.editCourseName(code, "Tên đã sửa");

        assertTrue(courses.isSuccessDisplayed(),
                "Phải hiển thị #success-msg. Lỗi hiện tại: " + (courses.isErrorDisplayed() ? courses.getErrorMessage() : "(không có)"));
        assertTrue(courses.getSuccessMessage().contains("Cập nhật khóa học thành công"), courses.getSuccessMessage());
        assertEquals(courses.getCourseName(code), "Tên đã sửa");
        assertEquals(courses.getCourseId(code), idBefore, "ID bản ghi phải giữ nguyên");
        assertEquals(courses.getRowCount(), rowsBefore, "Không được tạo thêm bản ghi mới");
        step("Đã cập nhật khóa học " + code);
    }

    @Test(groups = "selenium", description = "TC_SE_12 - Xóa khóa học")
    public void course_delete_removesRow() {
        CoursePage courses = loginAsAdmin();
        String code = TestData.uniqueCourseCode();
        courses.addCourse(code, "Khóa học sẽ bị xóa", "900000", "5", "Beginner");
        assertTrue(courses.hasCourse(code));

        courses.deleteCourse(code);

        assertTrue(courses.isSuccessDisplayed(), "Phải hiển thị #success-msg");
        assertTrue(courses.getSuccessMessage().contains("Đã xóa khóa học thành công"), courses.getSuccessMessage());
        assertFalse(courses.hasCourse(code), "Dòng khóa học phải biến mất");
        step("Đã xóa khóa học " + code);
    }

    @Test(groups = "selenium", description = "TC_SE_13 - Tìm kiếm khóa học theo từ khóa (có kết quả / không có kết quả)")
    public void course_search_filtersTable() {
        CoursePage courses = loginAsAdmin();

        courses.search("CS-001");
        assertEquals(courses.getRowCount(), 1, "Tìm 'CS-001' phải ra đúng 1 dòng");
        assertTrue(courses.hasCourse("CS-001"));
        step("Tìm kiếm CS-001");

        courses.search("khongtontai");
        assertEquals(courses.getRowCount(), 0, "Từ khóa không khớp phải ra 0 dòng");
        step("Tìm kiếm từ khóa không tồn tại");

        courses.search("");
        assertTrue(courses.getRowCount() >= 5, "Từ khóa rỗng phải trả về toàn bộ danh sách");
    }
}
