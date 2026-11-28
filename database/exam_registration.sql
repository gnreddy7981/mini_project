-- Fresh database setup for the admin-managed student profile application.
CREATE DATABASE IF NOT EXISTS db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db;

CREATE TABLE IF NOT EXISTS examreg (
    id     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    name   VARCHAR(100) NOT NULL,
    email  VARCHAR(150) NOT NULL,
    branch VARCHAR(50) NOT NULL,
    course VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_examreg_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_accounts (
    student_id    INT UNSIGNED NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    PRIMARY KEY (student_id),
    CONSTRAINT fk_student_accounts_profile FOREIGN KEY (student_id)
        REFERENCES examreg (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_courses (
    student_id INT UNSIGNED NOT NULL,
    course     VARCHAR(100) NOT NULL,
    score      DECIMAL(5,2) NULL,
    PRIMARY KEY (student_id, course),
    CONSTRAINT fk_student_courses_profile FOREIGN KEY (student_id)
        REFERENCES examreg (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;
