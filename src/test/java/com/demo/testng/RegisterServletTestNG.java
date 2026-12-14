package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

/** Servlet Test cho RegisterServlet (BR-AUTH-03, BR-AUTH-04). */
public class RegisterServletTestNG {

    private AuthService authService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher loginDispatcher;
    private RequestDispatcher registerDispatcher;
    private RegisterServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        loginDispatcher = mock(RequestDispatcher.class);
        registerDispatcher = mock(RequestDispatcher.class);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(loginDispatcher);
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(registerDispatcher);
        servlet = new RegisterServlet(authService);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_06 - RegisterServlet.doPost hợp lệ -> set success + forward login.jsp")
    public void doPost_validData_forwardsToLoginWithSuccess() throws Exception {
        when(req.getParameter("username")).thenReturn("newuser");
        when(req.getParameter("email")).thenReturn("new@mail.com");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");

        servlet.doPost(req, resp);

        verify(authService).register("newuser", "new@mail.com", "Pass123", "Pass123");
        verify(req).setAttribute(eq("success"), anyString());
        verify(loginDispatcher).forward(req, resp);
        verify(registerDispatcher, never()).forward(any(), any());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_07 - RegisterServlet.doPost dữ liệu sai -> set error, giữ username/email, forward register.jsp")
    public void doPost_invalidData_keepsInputAndShowsError() throws Exception {
        when(req.getParameter("username")).thenReturn("ab");
        when(req.getParameter("email")).thenReturn("bad@mail.com");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("ab", "bad@mail.com", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập phải từ 3–20 ký tự"));

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập phải từ 3–20 ký tự");
        verify(req).setAttribute("username", "ab");
        verify(req).setAttribute("email", "bad@mail.com");
        verify(registerDispatcher).forward(req, resp);
        verify(loginDispatcher, never()).forward(any(), any());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_08 - RegisterServlet.doGet -> forward register.jsp")
    public void doGet_forwardsToRegisterPage() throws Exception {
        servlet.doGet(req, resp);

        verify(registerDispatcher).forward(req, resp);
    }
}
