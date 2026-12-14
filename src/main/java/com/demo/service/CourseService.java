package com.demo.service;

import com.demo.model.Course;
import com.demo.repository.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CourseService {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,15}$");
    private static final double MAX_TUITION = 50_000_000.0;
    private static final int MAX_SLOTS = 200;

    private final DataStore dataStore;

    public CourseService() {
        this(DataStore.getInstance());
    }

    public CourseService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Course> findAll() {
        return dataStore.findAllCourses();
    }

    public Course findById(int id) {
        return dataStore.findCourseById(id);
    }

    public List<Course> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String normalized = keyword.trim().toLowerCase();
        List<Course> result = new ArrayList<>();
        for (Course c : dataStore.findAllCourses()) {
            if (c.getCode().toLowerCase().contains(normalized)
                    || c.getName().toLowerCase().contains(normalized)
                    || c.getLevel().toLowerCase().contains(normalized)) {
                result.add(c);
            }
        }
        return result;
    }

    public Course create(String code, String name, double tuition, int slots, String level) {
        String normalizedCode = validateAndNormalizeCode(code, null);
        String trimmedName = validateName(name);
        validateTuition(tuition);
        validateSlots(slots);
        String trimmedLevel = validateLevel(level);

        Course course = new Course(0, normalizedCode, trimmedName, tuition, slots, trimmedLevel);
        return dataStore.saveCourse(course);
    }

    public Course update(int id, String code, String name, double tuition, int slots, String level) {
        Course existing = dataStore.findCourseById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy khóa học với ID: " + id);
        }
        String normalizedCode = validateAndNormalizeCode(code, id);
        String trimmedName = validateName(name);
        validateTuition(tuition);
        validateSlots(slots);
        String trimmedLevel = validateLevel(level);

        Course updated = new Course(id, normalizedCode, trimmedName, tuition, slots, trimmedLevel);
        return dataStore.saveCourse(updated);
    }

    public void delete(int id) {
        boolean deleted = dataStore.deleteCourse(id);
        if (!deleted) {
            throw new IllegalArgumentException("Không tìm thấy khóa học với ID: " + id);
        }
    }

    private String validateAndNormalizeCode(String code, Integer currentId) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã khóa học không được để trống");
        }
        String normalized = code.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Mã khóa học phải từ 3–15 ký tự (chữ in hoa, số, dấu gạch ngang)");
        }
        Course byCode = dataStore.findCourseByCode(normalized);
        if (byCode != null && (currentId == null || byCode.getId() != currentId)) {
            throw new IllegalArgumentException("Mã khóa học đã tồn tại: " + normalized);
        }
        return normalized;
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khóa học không được để trống");
        }
        String trimmed = name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên khóa học phải từ 2–100 ký tự");
        }
        return trimmed;
    }

    private void validateTuition(double tuition) {
        if (tuition <= 0 || tuition > MAX_TUITION) {
            throw new IllegalArgumentException("Học phí phải lớn hơn 0 và không vượt quá 50.000.000 VNĐ");
        }
    }

    private void validateSlots(int slots) {
        if (slots < 0 || slots > MAX_SLOTS) {
            throw new IllegalArgumentException("Số chỗ phải từ 0 đến 200");
        }
    }

    private String validateLevel(String level) {
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Trình độ không được để trống");
        }
        String trimmed = level.trim();
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("Trình độ không được vượt quá 50 ký tự");
        }
        return trimmed;
    }
}
