package com.demo.testng;

import com.demo.model.Course;
import com.demo.service.CourseService;
import com.demo.servlet.CourseServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.Mockito.*;

/** Servlet Test cho CourseServlet (BR-COURSE-01, BR-COURSE-07, BR-COURSE-08). */
public class CourseServletTestNG {

    private static final String CTX = "/coursehub";

    private CourseService courseService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private CourseServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        courseService = mock(CourseService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn(CTX);
        when(req.getRequestDispatcher("/WEB-INF/views/courses.jsp")).thenReturn(dispatcher);
        servlet = new CourseServlet(courseService);
    }

    private void loggedIn() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new Object());
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_11 - CourseServlet.doGet chưa đăng nhập -> redirect /login, không đọc dữ liệu")
    public void doGet_unauthenticated_redirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect(CTX + "/login");
        verifyNoMoreInteractions(courseService);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_12 - CourseServlet.doPost chưa đăng nhập -> redirect /login, KHÔNG thêm/sửa/xóa dữ liệu")
    public void doPost_unauthenticated_redirectsToLoginAndDoesNotModify() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect(CTX + "/login");
        verify(courseService, never()).delete(anyInt());
        verify(courseService, never()).create(any(), any(), anyDouble(), anyInt(), any());
        verify(courseService, never()).update(anyInt(), any(), any(), anyDouble(), anyInt(), any());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_13 - CourseServlet.doGet đã đăng nhập, không keyword -> findAll() + forward courses.jsp")
    public void doGet_authenticatedNoKeyword_listsAll() throws Exception {
        loggedIn();
        List<Course> all = List.of(new Course(1, "CS-001", "Java", 1000, 10, "Beginner"));
        when(courseService.findAll()).thenReturn(all);

        servlet.doGet(req, resp);

        verify(courseService).findAll();
        verify(req).setAttribute("courses", all);
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_14 - CourseServlet.doGet có keyword -> gọi search(keyword)")
    public void doGet_withKeyword_callsSearch() throws Exception {
        loggedIn();
        when(req.getParameter("keyword")).thenReturn("selenium");
        when(courseService.search("selenium")).thenReturn(List.of());

        servlet.doGet(req, resp);

        verify(courseService).search("selenium");
        verify(courseService, never()).findAll();
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_15 - CourseServlet.doPost không có id -> create() + thông báo thành công")
    public void doPost_withoutId_createsCourse() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("code")).thenReturn("CS-100");
        when(req.getParameter("name")).thenReturn("Khóa mới");
        when(req.getParameter("tuition")).thenReturn("1500000");
        when(req.getParameter("slots")).thenReturn("20");
        when(req.getParameter("level")).thenReturn("Beginner");

        servlet.doPost(req, resp);

        verify(courseService).create("CS-100", "Khóa mới", 1_500_000d, 20, "Beginner");
        verify(req).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_16 - CourseServlet.doPost có tham số id -> update(id, ...) thay vì create()")
    public void doPost_withId_updatesCourse() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("2");
        when(req.getParameter("code")).thenReturn("CS-002");
        when(req.getParameter("name")).thenReturn("Tên mới");
        when(req.getParameter("tuition")).thenReturn("1800000");
        when(req.getParameter("slots")).thenReturn("25");
        when(req.getParameter("level")).thenReturn("Beginner");

        servlet.doPost(req, resp);

        verify(courseService).update(2, "CS-002", "Tên mới", 1_800_000d, 25, "Beginner");
        verify(courseService, never()).create(any(), any(), anyDouble(), anyInt(), any());
        verify(req).setAttribute(eq("success"), anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_17 - CourseServlet.doPost học phí không phải số -> thông báo lỗi, không gọi service")
    public void doPost_nonNumericTuition_showsError() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("tuition")).thenReturn("abc");
        when(req.getParameter("slots")).thenReturn("10");

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Học phí và số chỗ phải là số hợp lệ");
        verify(courseService, never()).create(any(), any(), anyDouble(), anyInt(), any());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_18 - CourseServlet.doPost action=delete -> delete(id) + thông báo thành công")
    public void doPost_delete_removesCourse() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("3");

        servlet.doPost(req, resp);

        verify(courseService).delete(3);
        verify(req).setAttribute("success", "Đã xóa khóa học thành công");
    }
}
