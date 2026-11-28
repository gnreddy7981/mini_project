package com.examreg.servlet;

import com.examreg.dao.StudentDAO;
import com.examreg.filter.SessionFilter;
import com.examreg.model.Student;
import com.examreg.util.PasswordUtil;
import com.examreg.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/student/login")
public class StudentLoginServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        if (session.getAttribute("student") != null) {
            resp.sendRedirect(req.getContextPath() + "/student/profile");
            return;
        }
        if (session.getAttribute("csrf") == null) {
            SessionFilter.initSecurity(session);
        }
        if ("registered".equals(req.getParameter("msg"))) {
            req.setAttribute("success", "Registration complete. Please log in.");
        } else if ("login-required".equals(req.getParameter("msg"))) {
            req.setAttribute("error", "Please log in to continue.");
        } else if ("logged-out".equals(req.getParameter("msg"))) {
            req.setAttribute("success", "You have been logged out.");
        }
        req.getRequestDispatcher("/student-login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String email = Validator.trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        String error;

        if (!SessionFilter.validCsrf(req.getSession(false), req.getParameter("csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token.");
            return;
        }
        if (!Validator.validEmail(email) || password == null || password.isEmpty()) {
            error = "Enter your email and password.";
        } else {
            try {
                Student student = studentDAO.findByEmail(email);
                if (student != null && PasswordUtil.verify(password, student.getPassword())) {
                    HttpSession oldSession = req.getSession(false);
                    if (oldSession != null) {
                        oldSession.invalidate();
                    }
                    HttpSession session = req.getSession(true);
                    student.setPassword(null);
                    session.setAttribute("student", student);
                    SessionFilter.initSecurity(session);
                    resp.sendRedirect(req.getContextPath() + "/student/profile");
                    return;
                }
                error = "Invalid email or password.";
            } catch (SQLException e) {
                getServletContext().log("Student login failed", e);
                error = "Service temporarily unavailable. Please try again.";
            }
        }

        req.setAttribute("error", error);
        req.setAttribute("email", email);
        req.getRequestDispatcher("/student-login.jsp").forward(req, resp);
    }
}
