package com.examreg.filter;

import com.examreg.util.PasswordUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Blocks access to protected pages/servlets without a valid session, including
 * direct requests to protected .jsp files. Also enforces a CSRF token on POSTs
 * and disables caching of protected pages (so Back after logout shows nothing).
 *
 * JSP forwards from servlets are not filtered (default dispatcher = REQUEST only).
 */
@WebFilter(urlPatterns = "/*")
public class SessionFilter implements Filter {

    private static final Set<String> STUDENT_PATHS = Set.of(
            "/student/profile", "/student/logout", "/student-profile.jsp");
    private static final Set<String> ADMIN_PATHS = Set.of(
            "/admin/dashboard", "/admin/dbcheck", "/admin/logout", "/admin-dashboard.jsp");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.length() > 1 && path.endsWith("/")) path = path.substring(0, path.length() - 1);
        String ctx = req.getContextPath();

        boolean studentArea = STUDENT_PATHS.contains(path);
        boolean adminArea = ADMIN_PATHS.contains(path);

        if (!studentArea && !adminArea) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean ok = session != null
                && (adminArea ? session.getAttribute("admin") != null : session.getAttribute("student") != null);

        if (!ok) {
            if (adminArea) {
                resp.sendRedirect(ctx + "/admin/login?msg=login-required");
            } else {
                resp.sendRedirect(ctx + "/student/login?msg=login-required");
            }
            return;
        }

        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        if (path.equals("/admin-dashboard.jsp")) { resp.sendRedirect(ctx + "/admin/dashboard"); return; }
        if (path.equals("/student-profile.jsp")) { resp.sendRedirect(ctx + "/student/profile"); return; }

        // CSRF check for state-changing requests
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            if (!validCsrf(session, req.getParameter("csrf"))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token.");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /** Called by login servlets after creating a fresh session. */
    public static void initSecurity(HttpSession session) {
        session.setAttribute("csrf", PasswordUtil.newToken());
        session.setMaxInactiveInterval(30 * 60);
    }

    public static boolean validCsrf(HttpSession session, String actual) {
        String expected = session == null ? null : (String) session.getAttribute("csrf");
        return expected != null && actual != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}
