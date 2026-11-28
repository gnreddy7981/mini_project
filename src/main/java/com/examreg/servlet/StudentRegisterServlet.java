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

@WebServlet("/student/register")
public class StudentRegisterServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ensureCsrf(req.getSession());
        req.setAttribute("branches", Validator.BRANCHES);
        req.getRequestDispatcher("/student-register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (!SessionFilter.validCsrf(session, req.getParameter("csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token.");
            return;
        }

        Student student = new Student();
        student.setName(Validator.trim(req.getParameter("name")));
        student.setEmail(Validator.trim(req.getParameter("email")).toLowerCase());
        student.setBranch(Validator.trim(req.getParameter("branch")));
        student.setCourse(Validator.trim(req.getParameter("course")));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        String error = null;
        if (!Validator.validName(student.getName())) {
            error = "Enter a valid name (2-100 characters).";
        } else if (!Validator.validEmail(student.getEmail())) {
            error = "Enter a valid email address.";
        } else if (!Validator.BRANCHES.contains(student.getBranch())) {
            error = "Select a valid branch.";
        } else if (!Validator.validCourse(student.getCourse())) {
            error = "Enter a valid course (2-100 characters).";
        } else if (!Validator.validPassword(password)) {
            error = "Password must be 8-72 characters with at least one letter and one digit.";
        } else if (!password.equals(confirmPassword)) {
            error = "Passwords do not match.";
        }

        if (error == null) {
            try {
                if (studentDAO.register(student, PasswordUtil.hash(password))) {
                    resp.sendRedirect(req.getContextPath() + "/student/login?msg=registered");
                    return;
                }
                error = "A student profile with this email already exists. Contact the administrator for account access.";
            } catch (SQLException e) {
                getServletContext().log("Student account registration failed", e);
                error = "Could not complete registration. Please try again later.";
            }
        }

        req.setAttribute("error", error);
        req.setAttribute("formStudent", student);
        ensureCsrf(req.getSession());
        req.setAttribute("branches", Validator.BRANCHES);
        req.getRequestDispatcher("/student-register.jsp").forward(req, resp);
    }

    private void ensureCsrf(HttpSession session) {
        if (session.getAttribute("csrf") == null) {
            SessionFilter.initSecurity(session);
        }
    }
}
