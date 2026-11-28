package com.examreg.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Student {
    private int id;
    private String name;
    private String email;
    private String branch;
    private String course;
    private String password;
    private List<StudentCourse> courses = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public List<StudentCourse> getCourses() { return courses; }
    public void setCourses(List<StudentCourse> courses) {
        this.courses = courses == null ? new ArrayList<>() : new ArrayList<>(courses);
    }

    public BigDecimal getAverageScore() {
        BigDecimal average = calculateAverage();
        return average == null ? null : average.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateAverage() {
        if (courses.isEmpty()) {
            return null;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (StudentCourse registeredCourse : courses) {
            if (registeredCourse.getScore() == null) {
                return null;
            }
            total = total.add(registeredCourse.getScore());
        }
        return total.divide(BigDecimal.valueOf(courses.size()), MathContext.DECIMAL128);
    }

    public String getPerformance() {
        BigDecimal average = calculateAverage();
        if (average == null) return "Not graded";
        if (average.compareTo(BigDecimal.valueOf(90)) > 0) return "Excellent performance";
        if (average.compareTo(BigDecimal.valueOf(80)) > 0) return "Very good";
        if (average.compareTo(BigDecimal.valueOf(70)) > 0) return "Good";
        if (average.compareTo(BigDecimal.valueOf(60)) > 0) return "Average";
        if (average.compareTo(BigDecimal.valueOf(50)) > 0) return "Below average";
        if (average.compareTo(BigDecimal.valueOf(40)) >= 0) return "Poor";
        return "Bad";
    }

    public String getQualificationStatus() {
        BigDecimal average = calculateAverage();
        if (average == null) return "Not graded";
        return average.compareTo(BigDecimal.valueOf(40)) >= 0 ? "Qualified" : "Not qualified";
    }
}
