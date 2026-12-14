package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

/**
 * Servlet Test cho LoginServlet (BR-AUTH-01, BR-AUTH-02) bằng cách mock
 * HttpServletRequest / HttpServletResponse / HttpSession / RequestDispatcher / AuthService.
 */
public class LoginServletTestNG {

    private static final String CTX = "/coursehub";

    private AuthService authService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private LoginServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn(CTX);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
        servlet = new LoginServlet(authService);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_01 - LoginServlet.doGet khi chưa đăng nhập -> forward login.jsp")
    public void doGet_noSession_forwardsToLoginPage() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_02 - LoginServlet.doGet khi đã đăng nhập -> redirect /courses")
    public void doGet_alreadyLoggedIn_redirectsToCourses() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "a@a.com", "x", "ADMIN", true));

        servlet.doGet(req, resp);

        verify(resp).sendRedirect(CTX + "/courses");
        verify(dispatcher, never()).forward(any(), any());
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_03 - LoginServlet.doPost thông tin hợp lệ -> tạo session + redirect /courses")
    public void doPost_validCredentials_createsSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@coursehub.local", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect(CTX + "/courses");
    }

    @Test(groups = {"regression"},
            description = "TC_NG_04 - LoginServlet.doPost sai mật khẩu -> set error + forward login.jsp, không tạo session")
    public void doPost_wrongCredentials_setsErrorAndForwards() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("sai");
        when(authService.login("admin", "sai")).thenReturn(null);

        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(req, resp);
        verify(req, never()).getSession(true);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_05 - LoginServlet.doPost tài khoản bị khóa -> hiển thị 'Tài khoản đã bị khóa'")
    public void doPost_lockedAccount_showsLockedMessage() throws Exception {
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123")).thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
