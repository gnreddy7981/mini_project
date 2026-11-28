package com.examreg.model;

import java.math.BigDecimal;

public class StudentCourse {
    private String course;
    private BigDecimal score;

    public StudentCourse() {}

    public StudentCourse(String course, BigDecimal score) {
        this.course = course;
        this.score = score;
    }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
}
