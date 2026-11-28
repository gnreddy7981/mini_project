package com.examreg.servlet;

import com.examreg.dao.StudentDAO;
import com.examreg.dao.DBConnection;
import com.examreg.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/student/profile")
public class StudentProfileServlet extends HttpServlet {
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Student sessionStudent = (Student) req.getSession().getAttribute("student");
        try {
            Student student = studentDAO.findById(sessionStudent.getId());
            if (student == null) {
                req.getSession().invalidate();
                resp.sendRedirect(req.getContextPath() + "/student/login?msg=login-required");
                return;
            }
            req.setAttribute("studentProfile", student);
            req.getRequestDispatcher("/student-profile.jsp").forward(req, resp);
        } catch (SQLException e) {
            getServletContext().log("Student profile load failed", e);
            if (DBConnection.isMissingTableError(e)) {
                req.setAttribute("databaseSetupRequired", true);
                req.setAttribute("error", "Database setup is incomplete. Run database/add_student_courses.sql for an existing database, or database/exam_registration.sql for a new one.");
            }
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Could not load student profile.");
        }
    }
}
