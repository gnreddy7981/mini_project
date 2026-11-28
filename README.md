# Student Profile Management

Java 17 · Jakarta Servlet/JSP · Embedded Tomcat 10.1 · MySQL · Maven

Students can register online and sign in to view their profiles. The administrator can view,
add, and edit profiles, including registered courses and scores. The `db.examreg` table stores
the student profile; course scores are stored separately in `student_courses`, and salted
password hashes are stored separately in `student_accounts`.

## Database

The MySQL password is read from the Windows `DB_PASSWORD` environment variable. The database
connection uses `DB_USER` (default `root`) and database `db`.

The previous app used a combined table containing passwords, exam registrations, and feedback.
To preserve student IDs, names, email addresses, and branches while converting that existing
table to the five-field profile table, run `database/migrate_examreg_to_student_profiles.sql`
**once** in MySQL Workbench. Existing course values were not present in the old table, so migrated
profiles get an empty course value. Fill those values from the administrator dashboard if known.
The migration intentionally removes old password hashes, year values, exam registrations, and
feedback. It does not modify other tables in the `db` database.

To enable student login for the migrated database, run `database/student_accounts.sql` after the
migration. Existing profiles' old password hashes were removed, so the administrator must edit a
profile and set a new password before that student can sign in.

For a fresh database, run `database/exam_registration.sql`. This creates both `examreg` and
`student_accounts` and the `student_courses` table.

For an existing profile database, run `database/add_student_courses.sql` once. It preserves
existing course names and leaves their scores blank until an administrator enters them.
Administrators can add one score from 0 to 100 for each registered course when it is available.
The student average is the arithmetic mean of all course scores and is shown once every course is
scored. An average of 40 or higher is qualified. Performance
labels are Excellent performance (>90), Very good (>80), Good (>70), Average (>60), Below average
(>50), Poor (40-50), and Bad (<40). Both the administrator and the student can see this summary;
a profile without scores is shown as Not graded.

## Run in IntelliJ IDEA Community Edition

No IntelliJ Ultimate features or separate Tomcat installation are required.

1. Open this project folder in IntelliJ and wait for Maven to load.
2. Restart IntelliJ after setting or changing the Windows `DB_PASSWORD` environment variable.
3. Go to **Run > Edit Configurations > + > Maven**.
4. Set the working directory to this project and the command line to `clean package exec:exec`.
5. Add `DB_USER=root` to the run configuration environment if needed.
6. Run the configuration and open `http://localhost:8080/`.
7. Students can select **Student registration** to create an account, then **Student login**.
   The administrator can sign in to view and edit profiles.

For an existing profile without a student login, the administrator can edit it and set a new
password; students can also register with a new email address.

The demo administrator login is `admin` / `Admin@123`. Change it before using the app beyond a
local class project. To use another port, set `PORT=8081` and browse to `http://localhost:8081/`.

## Database columns

| Column | Meaning |
|---|---|
| `id` | Automatically generated student ID |
| `name` | Student name |
| `email` | Student email (unique) |
| `branch` | Academic branch |
| `course` | Legacy first-course value, retained for compatibility |
| `student_courses` | Each student's registered course and optional score |
