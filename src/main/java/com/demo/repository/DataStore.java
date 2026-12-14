package com.demo.repository;

import com.demo.model.Course;
import com.demo.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class DataStore {
    private static final String USERS_CSV = "/data/users.csv";
    private static final String COURSES_CSV = "/data/courses.csv";

    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final AtomicInteger userIdGenerator = new AtomicInteger(0);
    private final AtomicInteger courseIdGenerator = new AtomicInteger(0);

    private DataStore() {
        reset();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public synchronized void reset() {
        users.clear();
        courses.clear();
        loadUsers();
        loadCourses();
    }

    private void loadUsers() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(USERS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + USERS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    User user = new User(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            Boolean.parseBoolean(parts[5].trim())
                    );
                    users.add(user);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + USERS_CSV, e);
        }
        userIdGenerator.set(maxId);
    }

    private void loadCourses() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(COURSES_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + COURSES_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    Course course = new Course(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            Double.parseDouble(parts[3].trim()),
                            Integer.parseInt(parts[4].trim()),
                            parts[5].trim()
                    );
                    courses.add(course);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + COURSES_CSV, e);
        }
        courseIdGenerator.set(maxId);
    }

    public synchronized List<User> findAllUsers() {
        List<User> copy = new ArrayList<>();
        for (User u : users) {
            copy.add(copyUser(u));
        }
        return copy;
    }

    public synchronized User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return copyUser(u);
            }
        }
        return null;
    }

    public synchronized User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return copyUser(u);
            }
        }
        return null;
    }

    public synchronized User saveUser(User user) {
        if (user.getId() <= 0) {
            User created = new User(
                    userIdGenerator.incrementAndGet(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getRole(),
                    user.isActive()
            );
            users.add(created);
            return copyUser(created);
        }
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == user.getId()) {
                User updated = copyUser(user);
                users.set(i, updated);
                return copyUser(updated);
            }
        }
        users.add(copyUser(user));
        return copyUser(user);
    }

    public synchronized List<Course> findAllCourses() {
        List<Course> copy = new ArrayList<>();
        for (Course c : courses) {
            copy.add(copyCourse(c));
        }
        return copy;
    }

    public synchronized Course findCourseById(int id) {
        for (Course c : courses) {
            if (c.getId() == id) {
                return copyCourse(c);
            }
        }
        return null;
    }

    public synchronized Course findCourseByCode(String code) {
        if (code == null) {
            return null;
        }
        for (Course c : courses) {
            if (c.getCode().equalsIgnoreCase(code.trim())) {
                return copyCourse(c);
            }
        }
        return null;
    }

    public synchronized Course saveCourse(Course course) {
        if (course.getId() <= 0) {
            Course created = new Course(
                    courseIdGenerator.incrementAndGet(),
                    course.getCode(),
                    course.getName(),
                    course.getTuition(),
                    course.getSlots(),
                    course.getLevel()
            );
            courses.add(created);
            return copyCourse(created);
        }
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() == course.getId()) {
                Course updated = copyCourse(course);
                courses.set(i, updated);
                return copyCourse(updated);
            }
        }
        courses.add(copyCourse(course));
        return copyCourse(course);
    }

    public synchronized boolean deleteCourse(int id) {
        return courses.removeIf(c -> c.getId() == id);
    }

    private User copyUser(User u) {
        return new User(u.getId(), u.getUsername(), u.getEmail(), u.getPassword(), u.getRole(), u.isActive());
    }

    private Course copyCourse(Course c) {
        return new Course(c.getId(), c.getCode(), c.getName(), c.getTuition(), c.getSlots(), c.getLevel());
    }
}
