-- One-time migration from the earlier combined exam-registration table.
-- Preserves student ID, name, email, and branch; set course after migration.
-- Removes passwords, year, exam registrations, and feedback by replacing examreg.

USE db;

CREATE TABLE examreg_profiles (
    id     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    name   VARCHAR(100) NOT NULL,
    email  VARCHAR(150) NOT NULL,
    branch VARCHAR(50) NOT NULL,
    course VARCHAR(100) NOT NULL DEFAULT '',
    PRIMARY KEY (id),
    UNIQUE KEY uq_examreg_profiles_email (email)
) ENGINE=InnoDB;

INSERT INTO examreg_profiles (id, name, email, branch)
SELECT id, name, email, branch
FROM examreg
WHERE record_type = 'STUDENT';

DROP TABLE examreg;
RENAME TABLE examreg_profiles TO examreg;
