package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

/** Servlet Test cho LogoutServlet (BR-AUTH-05). */
public class LogoutServletTestNG {

    private static final String CTX = "/coursehub";

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private LogoutServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        when(req.getContextPath()).thenReturn(CTX);
        servlet = new LogoutServlet(mock(AuthService.class));
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_09 - LogoutServlet.doGet có session -> invalidate() + redirect /login")
    public void doGet_withSession_invalidatesAndRedirects() throws Exception {
        when(req.getSession(false)).thenReturn(session);

        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect(CTX + "/login");
    }

    @Test(groups = {"regression"},
            description = "TC_NG_10 - LogoutServlet.doPost không có session -> không lỗi, vẫn redirect /login")
    public void doPost_withoutSession_stillRedirects() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doPost(req, resp);

        verify(resp).sendRedirect(CTX + "/login");
    }
}
