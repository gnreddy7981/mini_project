package com.examreg.servlet;

import com.examreg.dao.StudentDAO;
import com.examreg.dao.DBConnection;
import com.examreg.filter.SessionFilter;
import com.examreg.model.Student;
import com.examreg.model.StudentCourse;
import com.examreg.util.PasswordUtil;
import com.examreg.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Admin-only student profile management. */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int editId = parseId(req.getParameter("edit"));
        if (editId > 0) {
            try {
                Student student = studentDAO.findById(editId);
                if (student == null) {
                    req.setAttribute("error", "Student profile not found.");
                } else {
                    req.setAttribute("formStudent", student);
                }
            } catch (SQLException e) {
                getServletContext().log("Student profile lookup failed", e);
                req.setAttribute("error", "Could not load the student profile.");
            }
        }
        render(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Student student = new Student();
        student.setName(Validator.trim(req.getParameter("name")));
        student.setEmail(Validator.trim(req.getParameter("email")).toLowerCase());
        student.setBranch(Validator.trim(req.getParameter("branch")));
        student.setId(parseId(req.getParameter("id")));
        String courseError = readCourses(req, student);
        String newPassword = req.getParameter("newPassword");
        boolean resetPassword = newPassword != null && !newPassword.isBlank();

        String error = null;
        if (!SessionFilter.validCsrf(req.getSession(false), req.getParameter("csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token.");
            return;
        } else if (!Validator.validName(student.getName())) {
            error = "Enter a valid name (2-100 characters).";
        } else if (!Validator.validEmail(student.getEmail())) {
            error = "Enter a valid email address.";
        } else if (!Validator.BRANCHES.contains(student.getBranch())) {
            error = "Select a valid branch.";
        } else if (courseError != null) {
            error = courseError;
        } else if (resetPassword && !Validator.validPassword(newPassword)) {
            error = "Password must be 8-72 characters with at least one letter and one digit.";
        }

        if (error == null) {
            try {
                String passwordHash = resetPassword ? PasswordUtil.hash(newPassword) : null;
                if (student.getId() == 0) {
                    if (studentDAO.create(student, passwordHash)) {
                        req.getSession().setAttribute("flash", "Student profile added.");
                        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
                        return;
                    }
                    error = "A student profile with this email already exists.";
                } else {
                    int updated = studentDAO.update(student, passwordHash);
                    if (updated == 1) {
                        req.getSession().setAttribute("flash", "Student profile updated.");
                        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
                        return;
                    }
                    error = updated == -1
                            ? "A student profile with this email already exists."
                            : "Student profile not found.";
                }
            } catch (SQLException e) {
                getServletContext().log("Student profile save failed", e);
                error = "Could not save the student profile. Please try again.";
            }
        }

        req.setAttribute("error", error);
        req.setAttribute("formStudent", student);
        render(req, resp);
    }

    private void render(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("branches", Validator.BRANCHES);
        req.setAttribute("students", Collections.emptyList());
        try {
            req.setAttribute("students", studentDAO.findAll());
        } catch (SQLException e) {
            getServletContext().log("Admin dashboard failed", e);
            req.setAttribute("error", DBConnection.isMissingTableError(e)
                    ? "Database setup is incomplete. Run database/add_student_courses.sql for an existing database, or database/exam_registration.sql for a new one."
                    : "Could not load data from the database.");
        }
        req.getRequestDispatcher("/admin-dashboard.jsp").forward(req, resp);
    }

    private int parseId(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : 0;
        } catch (NumberFormatException | NullPointerException e) {
            return 0;
        }
    }

    private String readCourses(HttpServletRequest req, Student student) {
        String[] names = req.getParameterValues("courseName");
        String[] scores = req.getParameterValues("courseScore");
        if (names == null || scores == null || names.length == 0 || names.length != scores.length) {
            return "Add at least one course.";
        }

        List<StudentCourse> courses = new ArrayList<>();
        Set<String> seenCourses = new HashSet<>();
        for (int i = 0; i < names.length; i++) {
            String name = Validator.trim(names[i]);
            String rawScore = Validator.trim(scores[i]);
            if (!Validator.validCourse(name)) {
                return "Enter a valid course name (2-100 characters) for every course.";
            }
            if (!seenCourses.add(name.toLowerCase(Locale.ROOT))) {
                return "Each registered course must be unique.";
            }
            if (rawScore.isEmpty()) {
                courses.add(new StudentCourse(name, null));
                continue;
            }
            BigDecimal score;
            try {
                score = new BigDecimal(rawScore).setScale(2, RoundingMode.UNNECESSARY);
            } catch (NumberFormatException | ArithmeticException e) {
                return "Enter a valid score from 0 to 100 for every course.";
            }
            if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0) {
                return "Enter a valid score from 0 to 100 for every course.";
            }
            courses.add(new StudentCourse(name, score));
        }

        student.setCourses(courses);
        student.setCourse(courses.get(0).getCourse());
        return null;
    }
}
