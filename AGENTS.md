# AGENTS.md: Student Performance Tracking & Early Warning System (v3)

> Read this file fully before touching any code. Follow it exactly. If something is not covered here, ASK the user. Do not guess, do not invent libraries, classes or files.

## 1. Project Summary
Desktop app (Java + JavaFX) that stores students, courses, teachers, attendance and marks, calculates performance, and automatically raises **early warning alerts** for at-risk students.
University project (CT-263 Object-Oriented Analysis & Design). The owner must EXPLAIN every file to a teacher, so **everything except the core OOP parts must stay as simple as possible**.

## 2. Two Kinds of Code

### A. CORE PARTS: MANDATORY, DO NOT REMOVE, RENAME OR SIMPLIFY
| Core concept | Classes |
|---|---|
| **Inheritance** | `User` (abstract) -> `Student`, `Teacher`, `Admin` |
| **Singleton** | `DatabaseConnection.getInstance()` |
| **Factory** | `UserFactory.createUser(role, ...)` returns Student / Teacher / Admin |
| **Strategy** | `WarningStrategy` interface -> `AttendanceWarningStrategy`, `LowMarksWarningStrategy` |
| **Observer** | `AlertManager` (subject) -> `TeacherAlertObserver`, `StudentAlertObserver` (via `AlertObserver` interface) |
| **DAO** | every `*DAO` class (only place with SQL) |
| **Aggregation** | `Course` holds a list of enrolled `Student`s (students exist without the course) |
| **Composition** | `Course` owns its `Assessment`s (an assessment cannot exist without a course) |

Each core class starts with a comment like `// PATTERN: Singleton` plus one line explaining why. These must be real code (real fields, real interfaces), not just comments. Never merge or inline them to "save code".

### B. EVERYTHING ELSE: KEEP SIMPLE
UI, services, validation, seed data. Smallest working version only. No extra features.

## 3. Fixed Tech Stack (do NOT change or add anything)
| Item | Value |
|---|---|
| Language | Java 21 |
| UI | JavaFX 21 (all javafx artifacts 21.0.x) |
| UI layout | FXML (verify in Scene Builder) + CSS |
| Build | Apache Maven |
| Database | SQLite via JDBC (`org.xerial:sqlite-jdbc`) |
| Run | `mvn clean javafx:run` |

**Forbidden:** Spring, Hibernate/JPA, Lombok, any ORM, extra UI libraries, `module-info.java`, Kotlin, web frameworks, **JUnit / any testing code (removed from scope)**, **CSV export or any export/file-writing feature (removed from scope)**. Password hashing = `java.security.MessageDigest` SHA-256.

## 4. Scope
Screens: Login, Dashboard, Students, Courses, Teachers, Attendance, Marks, Alerts, Reports.
- **Reports** is a **view-only** screen (performance summary table). No export, no CSV, no file saving.
- **No tests:** no `src/test` folder, no JUnit dependency in `pom.xml`.
- **No weighted grades:** no assessment `type`, no `weight_percent`, no GPA, no letter grades.
- **No trend/decline warning:** `MarksDeclineWarningStrategy` is removed.

Further simplifications are decided step by step with the user. Never remove or merge a feature on your own.

## 5. Folder Structure
```
StudentPerformanceTrackingSystem/
├── pom.xml
├── README.md
├── AGENTS.md
├── data/                              (SQLite .db created here at runtime)
└── src/main/
    ├── java/com/studentperformance/
    │   ├── Main.java
    │   ├── controller/   LoginController, DashboardController, StudentController,
    │   │                 CourseController, TeacherController, AttendanceController,
    │   │                 MarksController, AlertController, ReportController
    │   ├── model/        User (abstract), Student, Teacher, Admin, Course,
    │   │                 Enrollment, Assessment, Grade, Attendance, Alert
    │   ├── dao/          UserDAO, StudentDAO, TeacherDAO, CourseDAO, AssessmentDAO,
    │   │                 EnrollmentDAO, AttendanceDAO, GradeDAO, AlertDAO
    │   ├── service/      LoginService, StudentService, TeacherService, CourseService,
    │   │                 AttendanceService, PerformanceService, WarningService,
    │   │                 ReportService
    │   ├── strategy/     WarningStrategy, AttendanceWarningStrategy,
    │   │                 LowMarksWarningStrategy
    │   ├── observer/     AlertObserver, AlertManager,
    │   │                 TeacherAlertObserver, StudentAlertObserver
    │   ├── factory/      UserFactory
    │   └── util/         DatabaseConnection, PasswordUtil, SceneNavigator
    └── resources/
        ├── fxml/         login, dashboard, students, courses, teachers,
        │                 attendance, marks, alerts, reports (.fxml)
        ├── css/          style.css
        └── database/     schema.sql, seed.sql
```
Base package is always `com.studentperformance`. No `CsvExporter`, no `src/test`.

## 6. Layer Rules (strict)
```
FXML + CSS -> Controller -> Service -> DAO -> SQLite
```
- **FXML/CSS**: layout and look only, no logic.
- **Controller**: reads/writes UI fields, handles clicks. Calls ONLY services. Never DAO, never SQL.
- **Service**: business logic (percentages, validation, warning rules). Calls DAOs. Never UI classes.
- **DAO**: the only place with SQL. `PreparedStatement` always.
- **Model**: private fields, constructor, getters, setters. No SQL, no UI.

## 7. Early Warning Logic
```java
public interface WarningStrategy {
    // returns an Alert if the student is at risk, otherwise null
    Alert check(Student student, Course course);
}
```
| Strategy | Condition | Alert level |
|---|---|---|
| `AttendanceWarningStrategy` | attendance % < 75 | WARNING |
| `LowMarksWarningStrategy` | average marks % < 50 | AT_RISK |

Thresholds are named constants at the top of each class. `WarningService` loops over a `List<WarningStrategy>`, saves each returned alert with `AlertDAO`, then calls `AlertManager.notifyObservers(alert)`. Observers are simulated (UI list + console message), no real email. Avoid duplicate unread alerts for the same student + course + level.

## 7b. Marks Calculation (simplified)
Each `Assessment` has only `title` and `totalMarks` (e.g. Quiz 10, Assignment 10, Mid 30, Final 50). Each `Grade` has `obtainedMarks`. The ONLY formula used anywhere:
```
Marks % = (sum of obtained marks / sum of total marks) x 100
```
Only assessments that have a grade entered are counted. Put this in ONE method, `PerformanceService.calculateMarksPercentage(...)`, and reuse it everywhere (Marks screen, Reports, `LowMarksWarningStrategy`). No weights, no GPA, no letter grades.

## 8. Database (SQLite)
- File: `data/student_performance.db` (create `data/` in code if missing). URL: `jdbc:sqlite:data/student_performance.db`.
- `DatabaseConnection` (Singleton) returns the `Connection`, runs `PRAGMA foreign_keys = ON;`, runs `schema.sql` on start (`CREATE TABLE IF NOT EXISTS`), and `seed.sql` only if `users` is empty.
- **Important:** `CREATE TABLE IF NOT EXISTS` does not update old tables. After any schema change, delete `data/student_performance.db` before running.
- Tables follow the existing `schema.sql`, with ONE change: `assessments` is `(id, course_id, title, total_marks)`. The `type` and `weight_percent` columns are removed. Do not rename other tables or columns without the user's approval.

## 9. UI Rules
One `.fxml` per screen with a matching controller; root has `fx:controller`; controls have `fx:id`; handlers use `onAction="#handleXxx"` with `@FXML`; screens load only through `SceneNavigator.switchTo(...)`; styling only via `style.css` classes; errors shown with JavaFX `Alert` dialogs.

## 10. Code Style (must be easy to explain)
- Plain `for` loops and `if` statements. Avoid streams, complex lambdas, generics tricks, reflection, `var`, records.
- **Meaningful names**: `calculateAttendancePercentage`, `findStudentsByCourseId`. Never `x`, `temp`, `data1`.
- PascalCase classes, camelCase methods/variables, UPPER_SNAKE_CASE constants.
- Every class starts with a 2-3 line comment: what it does + its layer/pattern.
- Methods under ~30 lines. Short comments for non-obvious logic.
- No unused code, no TODO placeholders, no mock data in production classes.

## 11. How to Make Changes (IMPORTANT)
The project **already exists and works**. Never rebuild from scratch and never refactor on your own.
1. Do **only** the one change the user asks for.
2. Before editing, list the files you will delete/modify and wait for approval.
3. Make minimal, targeted edits. Remove all leftover imports and references to deleted things.
4. Run `mvn clean javafx:run` and confirm it compiles and starts. Report what was and was not tested.
5. Stop and wait for the next instruction.

## 12. Anti-Hallucination Checklist
- Use only JDK, JavaFX, JDBC, sqlite-jdbc classes. If unsure an API exists, do not use it. Ask.
- Do not rename or move anything from Section 5, and do not change stack or architecture.
- Always output **complete files**, never "...rest of the code".
- Never claim something works unless you ran it.
- If a requirement is unclear or conflicts with this file, stop and ask.

## 13. Report Alignment
UML diagrams and design-pattern explanations must match the final code. If classes or relationships change, tell the user so the diagrams can be updated.