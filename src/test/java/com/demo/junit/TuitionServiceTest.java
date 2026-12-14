package com.demo.junit;

import com.demo.service.TuitionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test tầng Service: TuitionService.calculateTuition (BR-TUITION-01 .. BR-TUITION-04).
 * Thứ tự tính: subtotal -> bulk discount -> scholarship (có ngưỡng áp dụng trên afterBulk & trần) -> làm tròn.
 */
class TuitionServiceTest {

    private final TuitionService tuitionService = new TuitionService();

    @ParameterizedTest(name = "TC_JU_32 - base={0}, students={1} -> {2}")
    @CsvSource({
            "1000000, 1,  1000000",   // 0%
            "1000000, 2,  2000000",   // biên trên của bậc 0%
            "1000000, 3,  2700000",   // biên dưới của bậc 10%
            "1000000, 5,  4500000",   // biên trên của bậc 10%
            "1000000, 6,  5100000",   // biên dưới của bậc 15%
            "1000000, 10, 8500000",   // bậc 15%
    })
    @DisplayName("TC_JU_32 - Giảm giá theo số lượng học viên (0% / 10% / 15%)")
    void bulkDiscountTiers(double base, int students, long expected) {
        assertEquals(expected, tuitionService.calculateTuition(base, students, null));
    }

    @ParameterizedTest(name = "TC_JU_33 - base={0}, students={1} -> IllegalArgumentException")
    @CsvSource({"0, 1", "-100, 1", "1000000, 0", "1000000, -3"})
    @DisplayName("TC_JU_33 - Đầu vào không hợp lệ (base <= 0 hoặc students < 1)")
    void invalidInput_throws(double base, int students) {
        assertThrows(IllegalArgumentException.class,
                () -> tuitionService.calculateTuition(base, students, null));
    }

    @ParameterizedTest(name = "TC_JU_34 - EARLY20 base={0}, students={1} -> {2}")
    @CsvSource({
            "3000000, 1, 2400000",   // afterBulk 3.000.000 -> giảm 20% = 600.000 (< trần)
            "5000000, 1, 4200000",   // 20% = 1.000.000 -> bị chặn trần 800.000
            "2000000, 1, 1600000",   // đúng biên afterBulk = 2.000.000 -> vẫn được giảm 400.000
            "1999999, 1, 1999999",   // sát dưới biên -> không giảm, không lỗi
    })
    @DisplayName("TC_JU_34 - EARLY20: áp dụng, trần 800.000 và giá trị biên 2.000.000")
    void earlyScholarship_basicAndBoundary(double base, int students, long expected) {
        assertEquals(expected, tuitionService.calculateTuition(base, students, "EARLY20"));
    }

    @ParameterizedTest(name = "TC_JU_35 - EARLY20 ngưỡng tính trên afterBulk: base={0}, students={1} -> {2}")
    @CsvSource({
            // subtotal >= 2.000.000 nhưng afterBulk < 2.000.000 -> KHÔNG được giảm thêm (BR-TUITION-03)
            "700000, 3, 1890000",    // subtotal 2.100.000 | afterBulk 1.890.000
            "380000, 6, 1938000",    // subtotal 2.280.000 | afterBulk 1.938.000
            // afterBulk >= 2.000.000 -> được giảm
            "400000, 6, 1632000",    // subtotal 2.400.000 | afterBulk 2.040.000 | giảm 408.000
    })
    @DisplayName("TC_JU_35 - EARLY20 phải xét ngưỡng 2.000.000 trên afterBulk (không phải subtotal)")
    void earlyScholarship_thresholdUsesAfterBulk(double base, int students, long expected) {
        assertEquals(expected, tuitionService.calculateTuition(base, students, "EARLY20"));
    }

    @ParameterizedTest(name = "TC_JU_36 - ALUMNI10 base={0}, students={1} -> {2}")
    @CsvSource({
            "1000000, 1, 900000",    // đúng biên afterBulk = 1.000.000 -> giảm 100.000
            "999999,  1, 999999",    // sát dưới biên -> không giảm
            "5000000, 1, 4700000",   // 10% = 500.000 -> bị chặn trần 300.000
            "400000,  3, 972000",    // afterBulk 1.080.000 -> giảm 108.000
            "300000,  3, 810000",    // afterBulk 810.000 < 1.000.000 -> không giảm
    })
    @DisplayName("TC_JU_36 - ALUMNI10: áp dụng, trần 300.000 và giá trị biên 1.000.000")
    void alumniScholarship(double base, int students, long expected) {
        assertEquals(expected, tuitionService.calculateTuition(base, students, "ALUMNI10"));
    }

    @Test
    @DisplayName("TC_JU_37 - Mã học bổng được trim() và không phân biệt hoa/thường")
    void scholarshipCode_normalized() {
        assertEquals(2_400_000, tuitionService.calculateTuition(3_000_000, 1, "  early20 "));
        assertEquals(900_000, tuitionService.calculateTuition(1_000_000, 1, "alumni10"));
    }

    @ParameterizedTest(name = "TC_JU_38 - mã null/rỗng [{0}] -> không giảm thêm")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("TC_JU_38 - Mã học bổng null/rỗng không áp dụng giảm giá thêm")
    void scholarshipCode_blank_noDiscount(String code) {
        assertEquals(3_000_000, tuitionService.calculateTuition(3_000_000, 1, code));
    }

    @ParameterizedTest(name = "TC_JU_39 - mã không hợp lệ [{0}]")
    @ValueSource(strings = {"INVALID", "EARLY30", "ALUMNI", "EARLY-20"})
    @DisplayName("TC_JU_39 - Mã học bổng không hợp lệ ném IllegalArgumentException")
    void scholarshipCode_invalid_throws(String code) {
        assertThrows(IllegalArgumentException.class,
                () -> tuitionService.calculateTuition(3_000_000, 1, code));
    }

    @Test
    @DisplayName("TC_JU_40 - Làm tròn đến hàng đơn vị (Math.round)")
    void result_isRoundedToUnit() {
        // 333.333 x 3 = 999.999 -> giảm 10% = 899.999,1 -> làm tròn 899.999
        assertEquals(899_999L, tuitionService.calculateTuition(333_333, 3, null));
    }
}
