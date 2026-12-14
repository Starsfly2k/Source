package com.demo.servlet;

import com.demo.model.Course;
import com.demo.service.CourseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class CourseServlet extends HttpServlet {
    private final CourseService courseService;

    public CourseServlet() {
        this(new CourseService());
    }

    public CourseServlet(CourseService courseService) {
        this.courseService = courseService;
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String keyword = req.getParameter("keyword");
        List<Course> courses = (keyword == null || keyword.trim().isEmpty())
                ? courseService.findAll()
                : courseService.search(keyword);
        req.setAttribute("courses", courses);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/courses.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Seeded Bug #2: Thiếu kiểm tra isAuthenticated(req) trong doPost()
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                courseService.delete(id);
                req.setAttribute("success", "Đã xóa khóa học thành công");
            } else {
                String idParam = req.getParameter("id");
                String code = req.getParameter("code");
                String name = req.getParameter("name");
                String level = req.getParameter("level");

                double tuition;
                int slots;
                try {
                    tuition = Double.parseDouble(req.getParameter("tuition"));
                    slots = Integer.parseInt(req.getParameter("slots"));
                } catch (NumberFormatException | NullPointerException e) {
                    throw new IllegalArgumentException("Học phí và số chỗ phải là số hợp lệ");
                }

                if (idParam == null || idParam.trim().isEmpty()) {
                    courseService.create(code, name, tuition, slots, level);
                    req.setAttribute("success", "Thêm khóa học mới thành công");
                } else {
                    int id = Integer.parseInt(idParam.trim());
                    courseService.update(id, code, name, tuition, slots, level);
                    req.setAttribute("success", "Cập nhật khóa học thành công");
                }
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("courses", courseService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/courses.jsp").forward(req, resp);
    }
}
