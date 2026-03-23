# Course Management System v2 — JavaFX MVC

A fully-featured desktop application using **Java 17 + JavaFX 21**,
**AtlantaFX PrimerLight** theme, and **Ikonli** vector icons.
All data persists in **CSV files** — no database required.

---

## What's new in v2

| Feature | Detail |
|---|---|
| **AtlantaFX PrimerLight** | GitHub-inspired professional theme applied globally |
| **Ikonli FontAwesome 5** | Vector icons throughout nav, buttons, and headers |
| **DatePicker** | All due-date fields use a native calendar date picker |
| **PDF Homework Submission** | Students upload PDFs; files stored in `./submissions/` |
| **Grade + Remarks** | Teachers open, view PDFs, then enter grade + written remarks |
| **Admin simplified** | Admin manages Users, Courses, Enrollments only — Assignments & Grades owned by Teachers |
| **Status badges** | Submissions show SUBMITTED / GRADED colour badges |

---

## Project Structure

```
CourseManagementSystem/
├── pom.xml
├── data/                     ← Auto-created at first run
│   ├── users.csv
│   ├── courses.csv
│   ├── assignments.csv
│   ├── grades.csv            ← Now includes `remarks` column
│   ├── enrollments.csv
│   └── submissions.csv       ← NEW: tracks PDF submissions
├── submissions/              ← Auto-created; stores uploaded PDF files
└── src/cms/
    ├── Main.java
    ├── model/
    │   ├── User.java
    │   ├── Course.java
    │   ├── Assignment.java
    │   ├── Grade.java         ← + remarks field
    │   ├── Enrollment.java
    │   ├── Submission.java    ← NEW
    │   └── dao/
    │       ├── BaseDAO.java
    │       ├── UserDAO.java
    │       ├── CourseDAO.java
    │       ├── AssignmentDAO.java
    │       ├── GradeDAO.java
    │       ├── EnrollmentDAO.java
    │       └── SubmissionDAO.java  ← NEW
    ├── controller/
    │   ├── LoginController.java
    │   ├── RegisterController.java
    │   ├── AdminController.java    ← Users · Courses · Enrollments only
    │   ├── TeacherController.java  ← Assignments · Submissions · Grades
    │   └── StudentController.java  ← View + PDF upload
    ├── view/
    │   ├── MainApp.java       ← Applies PrimerLight theme
    │   ├── LoginView.java
    │   ├── RegisterView.java
    │   ├── AdminDashboardView.java
    │   ├── TeacherDashboardView.java
    │   └── StudentDashboardView.java
    └── util/
        ├── AppContext.java
        ├── ValidationUtil.java
        └── StyleUtil.java     ← AtlantaFX Styles + Ikonli icon factories
```

---

## Role Breakdown

### Admin (3 tabs)
- **Users** – Add/delete any user (Admin / Teacher / Student)
- **Courses** – Add/delete courses, assign a Teacher
- **Enrollments** – Enroll / remove students from courses

### Teacher (4 tabs)
- **Assignments** – Create assignments with a DatePicker for due date; filter by course; delete
- **Submissions** – See all student PDF uploads; click **View PDF** (opens in system viewer); click **Grade** to enter grade + remarks; status updates to GRADED
- **Grades** – Full grade ledger with remarks; delete entries (also resets submission to SUBMITTED)
- **Student Roster** – All students enrolled in teacher's courses

### Student (4 tabs)
- **My Courses** – Enrolled courses with teacher name
- **Assignments** – All assignments; filter by course
- **Submit Work** – Choose course → assignment → Browse PDF → Submit; view own submission history with status badges
- **My Grades** – Grades with teacher remarks

---

## Default Login

```
Email:    admin@cms.com
Password: admin123
```

---

## Build & Run

```bash
# Development (Maven + JavaFX plugin)
mvn javafx:run

# Production fat JAR
mvn package -q
java -jar target/CourseManagementSystem-2.0.0.jar
```

**Requirements:** Java 17+, Maven 3.8+, internet access for first build (Maven downloads dependencies).

---

## Dependencies

| Library | Version | Purpose |
|---|---|---|
| JavaFX | 21.0.1 | GUI framework |
| AtlantaFX | 2.0.1 | PrimerLight theme |
| Ikonli + FontAwesome 5 | 12.3.1 | Vector icons |
