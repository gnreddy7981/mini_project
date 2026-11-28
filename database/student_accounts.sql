-- Student password hashes are kept separate so db.examreg remains exactly five columns.
USE db;

CREATE TABLE IF NOT EXISTS student_accounts (
    student_id    INT UNSIGNED NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    PRIMARY KEY (student_id),
    CONSTRAINT fk_student_accounts_profile FOREIGN KEY (student_id)
        REFERENCES examreg (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;
