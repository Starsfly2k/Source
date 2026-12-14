package com.demo.junit;

import com.demo.model.Course;
import com.demo.repository.DataStore;
import com.demo.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test tầng Service: CourseService (BR-COURSE-02 .. BR-COURSE-08).
 * Dữ liệu seed: 5 khóa học CS-001..CS-005 (CS-005 có slots = 0).
 */
class CourseServiceTest {

    private CourseService courseService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        courseService = new CourseService();
    }

    @Test
    @DisplayName("TC_JU_17 - findAll trả về đủ 5 khóa học seed")
    void findAll_returnsSeedData() {
        assertEquals(5, courseService.findAll().size());
    }

    @Test
    @DisplayName("TC_JU_18 - Tạo khóa học hợp lệ: code được trim + in hoa, ID tự tăng")
    void create_valid_normalizesCodeAndAssignsId() {
        Course c = courseService.create("  cs-100 ", "  Khóa học mới  ", 1_000_000, 10, "  Beginner ");
        assertEquals(6, c.getId());
        assertEquals("CS-100", c.getCode());
        assertEquals("Khóa học mới", c.getName());
        assertEquals("Beginner", c.getLevel());
        assertEquals(6, courseService.findAll().size());
    }

    @ParameterizedTest(name = "TC_JU_19 - mã không hợp lệ [{0}]")
    @ValueSource(strings = {"AB", "ABCDEFGHIJKLMNOP", "CS_001", "CS 001", "CS@01", "MÃ-001"})
    @NullAndEmptySource
    @DisplayName("TC_JU_19 - Mã khóa học sai định dạng ném IllegalArgumentException")
    void create_invalidCode_throws(String code) {
        assertThrows(IllegalArgumentException.class,
                () -> courseService.create(code, "Tên hợp lệ", 1_000_000, 10, "Beginner"));
    }

    @ParameterizedTest(name = "TC_JU_20 - mã hợp lệ ở biên [{0}]")
    @ValueSource(strings = {"ABC", "ABCDEFGHIJKLMNO", "a1-"})
    @DisplayName("TC_JU_20 - Mã khóa học hợp lệ ở biên 3 và 15 ký tự")
    void create_codeBoundaryValid_ok(String code) {
        assertDoesNotThrow(() -> courseService.create(code, "Tên hợp lệ", 1_000_000, 10, "Beginner"));
    }

    @Test
    @DisplayName("TC_JU_21 - Mã trùng (không phân biệt hoa/thường) bị từ chối khi tạo")
    void create_duplicateCodeIgnoreCase_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> courseService.create("cs-001", "Tên khác", 1_000_000, 10, "Beginner"));
    }

    @ParameterizedTest(name = "TC_JU_22 - tên dài {0} ký tự -> hợp lệ={1}")
    @CsvSource({"1,false", "2,true", "100,true", "101,false"})
    @DisplayName("TC_JU_22 - Biên độ dài tên khóa học 2..100")
    void create_nameLengthBoundary(int length, boolean valid) {
        String name = "N".repeat(length);
        if (valid) {
            assertDoesNotThrow(() -> courseService.create("NAME-" + length, name, 1_000_000, 10, "Beginner"));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> courseService.create("NAME-" + length, name, 1_000_000, 10, "Beginner"));
        }
    }

    @ParameterizedTest(name = "TC_JU_23 - học phí {0} -> hợp lệ={1}")
    @CsvSource({
            "-1,         false",
            "0,          false",
            "0.01,       true",
            "1,          true",
            "50000000,   true",
            "50000001,   false",
    })
    @DisplayName("TC_JU_23 - Biên học phí (0, 50.000.000]")
    void create_tuitionBoundary(double tuition, boolean valid) {
        if (valid) {
            assertDoesNotThrow(() -> courseService.create("TUI-01", "Tên hợp lệ", tuition, 10, "Beginner"));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> courseService.create("TUI-01", "Tên hợp lệ", tuition, 10, "Beginner"));
        }
    }

    @ParameterizedTest(name = "TC_JU_24 - số chỗ {0} -> hợp lệ={1}")
    @CsvSource({"-1,false", "0,true", "1,true", "200,true", "201,false"})
    @DisplayName("TC_JU_24 - Biên số chỗ [0, 200] (0 là hợp lệ)")
    void create_slotsBoundary(int slots, boolean valid) {
        if (valid) {
            assertDoesNotThrow(() -> courseService.create("SLT-01", "Tên hợp lệ", 1_000_000, slots, "Beginner"));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> courseService.create("SLT-01", "Tên hợp lệ", 1_000_000, slots, "Beginner"));
        }
    }

    @ParameterizedTest(name = "TC_JU_25 - level dài {0} ký tự -> hợp lệ={1}")
    @CsvSource({"0,false", "1,true", "50,true", "51,false"})
    @DisplayName("TC_JU_25 - Biên độ dài trình độ (1..50)")
    void create_levelLengthBoundary(int length, boolean valid) {
        String level = "L".repeat(length);
        if (valid) {
            assertDoesNotThrow(() -> courseService.create("LVL-01", "Tên hợp lệ", 1_000_000, 10, level));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> courseService.create("LVL-01", "Tên hợp lệ", 1_000_000, 10, level));
        }
    }

    @Test
    @DisplayName("TC_JU_26 - Cập nhật giữ nguyên code của chính bản ghi, đổi các trường còn lại")
    void update_keepSameCode_ok() {
        Course updated = courseService.update(1, "CS-001", "Java 21 Nâng cao", 2_800_000, 35, "Advanced");
        assertEquals(1, updated.getId());
        assertEquals("CS-001", updated.getCode());
        assertEquals("Java 21 Nâng cao", courseService.findById(1).getName());
        assertEquals(5, courseService.findAll().size());   // không tạo bản ghi mới
    }

    @Test
    @DisplayName("TC_JU_27 - Cập nhật sang code của khóa học khác bị từ chối")
    void update_codeOfAnotherCourse_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> courseService.update(1, "CS-002", "Tên hợp lệ", 1_000_000, 10, "Beginner"));
    }

    @Test
    @DisplayName("TC_JU_28 - update/delete ID không tồn tại ném IllegalArgumentException đúng thông báo")
    void updateAndDelete_unknownId_throwsWithMessage() {
        IllegalArgumentException u = assertThrows(IllegalArgumentException.class,
                () -> courseService.update(999, "CS-999", "Tên hợp lệ", 1_000_000, 10, "Beginner"));
        assertEquals("Không tìm thấy khóa học với ID: 999", u.getMessage());

        IllegalArgumentException d = assertThrows(IllegalArgumentException.class,
                () -> courseService.delete(999));
        assertEquals("Không tìm thấy khóa học với ID: 999", d.getMessage());
    }

    @Test
    @DisplayName("TC_JU_29 - Xóa khóa học tồn tại thành công")
    void delete_existing_removesCourse() {
        courseService.delete(3);
        assertNull(courseService.findById(3));
        assertEquals(4, courseService.findAll().size());
    }

    @ParameterizedTest(name = "TC_JU_30 - search(\"{0}\") -> {1} kết quả")
    @CsvSource({
            "CS-001,        1",   // theo code
            "cs-00,         5",   // không phân biệt hoa/thường, khớp một phần
            "selenium,      1",   // theo name
            "ADVANCED,      2",   // theo level (CS-004, CS-005)
            "beginner,      2",   // theo level (CS-002, CS-003)
            "khongtontai,   0",   // không khớp
    })
    @DisplayName("TC_JU_30 - Tìm kiếm theo code/name/level, không phân biệt hoa/thường")
    void search_byKeyword(String keyword, int expectedCount) {
        assertEquals(expectedCount, courseService.search(keyword).size());
    }

    @ParameterizedTest(name = "TC_JU_31 - search rỗng/null [{0}] -> toàn bộ danh sách")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("TC_JU_31 - Keyword null/rỗng trả về toàn bộ danh sách")
    void search_blank_returnsAll(String keyword) {
        List<Course> result = courseService.search(keyword);
        assertEquals(5, result.size());
    }
}
