package com.examreg.servlet;

import com.examreg.filter.SessionFilter;
import com.examreg.util.PasswordUtil;
import com.examreg.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Admin login. Credentials come from web.xml context-params:
 *   admin.username and admin.password.hash (PBKDF2, see PasswordUtil).
 */
@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("admin") != null) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        String msg = req.getParameter("msg");
        if ("login-required".equals(msg)) req.setAttribute("error", "Please log in as admin to continue.");
        else if ("logged-out".equals(msg)) req.setAttribute("success", "Admin logged out.");
        req.getRequestDispatcher("/admin-login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = Validator.trim(req.getParameter("username"));
        String password = req.getParameter("password");

        String adminUser = getServletContext().getInitParameter("admin.username");
        String adminHash = getServletContext().getInitParameter("admin.password.hash");

        boolean userOk = adminUser != null && MessageDigest.isEqual(
                adminUser.getBytes(StandardCharsets.UTF_8), username.getBytes(StandardCharsets.UTF_8));
        boolean passOk = PasswordUtil.verify(password, adminHash);   // always evaluated

        if (userOk && passOk) {
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute("admin", username);
            SessionFilter.initSecurity(session);
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        req.setAttribute("error", "Invalid admin credentials.");
        req.setAttribute("username", username);
        req.getRequestDispatcher("/admin-login.jsp").forward(req, resp);
    }
}
