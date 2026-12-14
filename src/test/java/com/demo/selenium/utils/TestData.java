package com.demo.selenium.utils;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Sinh dữ liệu test động (gắn timestamp) để chạy lại bộ Selenium nhiều lần liên tiếp
 * mà không bị trùng username / email / mã khóa học trên RAM của AppServer.
 */
public final class TestData {
    private static final AtomicLong SEQ = new AtomicLong(System.currentTimeMillis());

    private TestData() {
    }

    /** 6 chữ số cuối của một bộ đếm tăng dần theo timestamp (luôn khác nhau trong cùng một lần chạy). */
    public static String suffix6() {
        String s = String.valueOf(SEQ.incrementAndGet());
        return s.substring(s.length() - 6);
    }

    /** Username hợp lệ ^[a-zA-Z0-9_]{3,20}$ (tối đa 20 ký tự). */
    public static String uniqueUsername() {
        return "qa_" + suffix6();
    }

    public static String uniqueEmail(String username) {
        return username + "@test.local";
    }

    /** Mã khóa học hợp lệ ^[A-Z0-9-]{3,15}$ : CS-<6 số cuối timestamp>. */
    public static String uniqueCourseCode() {
        return "CS-" + suffix6();
    }
}
