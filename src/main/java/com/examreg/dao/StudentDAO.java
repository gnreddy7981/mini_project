package com.examreg.dao;

import com.examreg.model.Student;
import com.examreg.model.StudentCourse;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentDAO {

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    public boolean register(Student student, String passwordHash) throws SQLException {
        String sql = "INSERT INTO examreg (name, email, branch, course) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int studentId;
                try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, student.getName());
                    statement.setString(2, student.getEmail());
                    statement.setString(3, student.getBranch());
                    statement.setString(4, student.getCourse());
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Student insert did not return a generated ID.");
                        }
                        studentId = keys.getInt(1);
                    }
                }
                savePassword(connection, studentId, passwordHash);
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                    return false;
                }
                throw e;
            }
        }
    }

    public boolean create(Student student, String passwordHash) throws SQLException {
        String sql = "INSERT INTO examreg (name, email, branch, course) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int studentId;
                try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, student.getName());
                    statement.setString(2, student.getEmail());
                    statement.setString(3, student.getBranch());
                    statement.setString(4, firstCourse(student));
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Student insert did not return a generated ID.");
                        }
                        studentId = keys.getInt(1);
                    }
                }
                saveCourses(connection, studentId, student);
                if (passwordHash != null) {
                    savePassword(connection, studentId, passwordHash);
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                    return false;
                }
                throw e;
            }
        }
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT s.id, s.name, s.email, s.branch, s.course, "
                   + "sc.course AS registered_course, sc.score AS course_score "
                   + "FROM examreg s LEFT JOIN student_courses sc ON sc.student_id = s.id "
                   + "WHERE s.id = ? ORDER BY sc.course";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                List<Student> students = mapStudents(results);
                return students.isEmpty() ? null : students.get(0);
            }
        }
    }

    public Student findByEmail(String email) throws SQLException {
        String sql = "SELECT s.id, s.name, s.email, s.branch, s.course, a.password_hash "
                   + "FROM examreg s JOIN student_accounts a ON a.student_id = s.id WHERE s.email = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return null;
                }
                Student student = map(results);
                student.setPassword(results.getString("password_hash"));
                return student;
            }
        }
    }

    public int update(Student student, String passwordHash) throws SQLException {
        String sql = "UPDATE examreg SET name = ?, email = ?, branch = ?, course = ? WHERE id = ?";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, student.getName());
                    statement.setString(2, student.getEmail());
                    statement.setString(3, student.getBranch());
                    statement.setString(4, firstCourse(student));
                    statement.setInt(5, student.getId());
                    updated = statement.executeUpdate();
                }
                if (updated == 0) {
                    try (PreparedStatement statement = connection.prepareStatement(
                            "SELECT 1 FROM examreg WHERE id = ?")) {
                        statement.setInt(1, student.getId());
                        try (ResultSet result = statement.executeQuery()) {
                            if (!result.next()) {
                                connection.rollback();
                                return 0;
                            }
                        }
                    }
                }
                saveCourses(connection, student.getId(), student);
                if (passwordHash != null) {
                    savePassword(connection, student.getId(), passwordHash);
                }
                connection.commit();
                return 1;
            } catch (SQLException e) {
                connection.rollback();
                if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                    return -1;
                }
                throw e;
            }
        }
    }

    private void savePassword(Connection connection, int studentId, String passwordHash) throws SQLException {
        String sql = "INSERT INTO student_accounts (student_id, password_hash) VALUES (?, ?) "
                   + "ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setString(2, passwordHash);
            statement.executeUpdate();
        }
    }

    private Student map(ResultSet results) throws SQLException {
        Student student = new Student();
        student.setId(results.getInt("id"));
        student.setName(results.getString("name"));
        student.setEmail(results.getString("email"));
        student.setBranch(results.getString("branch"));
        student.setCourse(results.getString("course"));
        return student;
    }

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT s.id, s.name, s.email, s.branch, s.course, "
                   + "sc.course AS registered_course, sc.score AS course_score "
                   + "FROM examreg s LEFT JOIN student_courses sc ON sc.student_id = s.id "
                   + "ORDER BY s.id, sc.course";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            return mapStudents(results);
        }
    }

    private List<Student> mapStudents(ResultSet results) throws SQLException {
        Map<Integer, Student> students = new LinkedHashMap<>();
        while (results.next()) {
            int studentId = results.getInt("id");
            Student student = students.get(studentId);
            if (student == null) {
                student = map(results);
                students.put(studentId, student);
            }
            String registeredCourse = results.getString("registered_course");
            if (registeredCourse != null) {
                student.getCourses().add(new StudentCourse(registeredCourse, results.getBigDecimal("course_score")));
            } else if (student.getCourses().isEmpty() && student.getCourse() != null
                    && !student.getCourse().isBlank()) {
                student.getCourses().add(new StudentCourse(student.getCourse(), null));
            }
        }
        return new ArrayList<>(students.values());
    }

    private String firstCourse(Student student) {
        return student.getCourses().isEmpty() ? student.getCourse() : student.getCourses().get(0).getCourse();
    }

    private void saveCourses(Connection connection, int studentId, Student student) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM student_courses WHERE student_id = ?")) {
            delete.setInt(1, studentId);
            delete.executeUpdate();
        }
        String sql = "INSERT INTO student_courses (student_id, course, score) VALUES (?, ?, ?)";
        try (PreparedStatement insert = connection.prepareStatement(sql)) {
            for (StudentCourse course : student.getCourses()) {
                insert.setInt(1, studentId);
                insert.setString(2, course.getCourse());
                if (course.getScore() == null) {
                    insert.setNull(3, Types.DECIMAL);
                } else {
                    insert.setBigDecimal(3, course.getScore());
                }
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

}
