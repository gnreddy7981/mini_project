-- Run once on an existing db.examreg installation to enable course scores.
USE db;

CREATE TABLE IF NOT EXISTS student_courses (
    student_id INT UNSIGNED NOT NULL,
    course     VARCHAR(100) NOT NULL,
    score      DECIMAL(5,2) NULL,
    PRIMARY KEY (student_id, course),
    CONSTRAINT fk_student_courses_profile FOREIGN KEY (student_id)
        REFERENCES examreg (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT IGNORE INTO student_courses (student_id, course, score)
SELECT id, course, NULL
FROM examreg
WHERE course <> '';
