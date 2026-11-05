# AGENTS.md: Student Performance Tracking & Early Warning System

> Read this file fully before writing any code. Follow it exactly. If something is not covered here, ASK the user. Do not guess, do not invent libraries, classes or files.

## 1. Project Summary
Desktop application (Java + JavaFX) that stores students, courses, teachers, attendance and marks, calculates performance, and automatically raises **early warning alerts** for at-risk students.
This is a university project (CT-263 Object-Oriented Analysis & Design). It must demonstrate: classes/objects, inheritance, aggregation/composition, and **design patterns** (Strategy, Observer, Factory, Singleton, DAO). The owner must be able to EXPLAIN every file to a teacher, so **code must stay simple**.

## 2. Fixed Tech Stack (do NOT change or add anything)
| Item | Value |
|---|---|
| Language | Java 21 |
| UI | JavaFX 21 (use version 21.0.x for all javafx artifacts) |
| UI layout | FXML files (designed/verified in Scene Builder) |
| UI styling | CSS |
| Build | Apache Maven |
| Database | SQLite via JDBC (`org.xerial:sqlite-jdbc`) |
| Tests | JUnit 5 |
| Run | `mvn clean javafx:run` |

**Forbidden:** Spring, Hibernate/JPA, Lombok, any ORM, any extra UI library (no ControlsFX, no JFoenix), `module-info.java`, Kotlin, web frameworks. Password hashing uses plain `java.security.MessageDigest` (SHA-256), no extra library.

## 3. Folder Structure (create exactly this)
```
StudentPerformanceTrackingSystem/
├── pom.xml
├── README.md
├── AGENTS.md
├── data/                          (SQLite .db file is created here at runtime)
└── src/
    ├── main/
    │   ├── java/com/studentperformance/
    │   │   ├── Main.java
    │   │   ├── controller/   LoginController, DashboardController, StudentController,
    │   │   │                 CourseController, TeacherController, AttendanceController,
    │   │   │                 MarksController, AlertController, ReportController
    │   │   ├── model/        User (abstract), Student, Teacher, Admin, Course,
    │   │   │                 Enrollment, Assessment, Grade, Attendance, Alert
    │   │   ├── dao/          StudentDAO, CourseDAO, TeacherDAO, EnrollmentDAO,
    │   │   │                 AttendanceDAO, GradeDAO, AlertDAO, UserDAO
    │   │   ├── service/      StudentService, CourseService, TeacherService,
    │   │   │                 AttendanceService, PerformanceService,
    │   │   │                 WarningService, ReportService, LoginService
    │   │   ├── strategy/     WarningStrategy, AttendanceWarningStrategy,
    │   │   │                 LowMarksWarningStrategy, MarksDeclineWarningStrategy
    │   │   ├── observer/     AlertObserver, AlertManager,
    │   │   │                 TeacherAlertObserver, StudentAlertObserver
    │   │   ├── factory/      UserFactory
    │   │   └── util/         DatabaseConnection, PasswordUtil, CsvExporter,
    │   │                     SceneNavigator
    │   └── resources/
    │       ├── fxml/         login, dashboard, students, courses, teachers,
    │       │                 attendance, marks, alerts, reports (.fxml)
    │       ├── css/          style.css
    │       └── database/     schema.sql, seed.sql
    └── test/java/com/studentperformance/
        ├── AttendanceWarningStrategyTest.java
        ├── LowMarksWarningStrategyTest.java
        └── PerformanceServiceTest.java
```
Base package is always `com.studentperformance`. Do not create other packages.

## 4. Layer Rules (strict)
```
FXML + CSS  ->  Controller  ->  Service  ->  DAO  ->  SQLite
```
- **FXML / CSS** (`resources/fxml`, `resources/css`): layout and look only. No logic.
- **Controller**: handles button clicks and reads/writes UI fields. Calls ONLY services. Never touches DAO or SQL.
- **Service**: business logic (calculate percentage, run warning rules, validate input). Calls DAOs. Never touches UI classes.
- **DAO**: the only place that contains SQL. One DAO per table. Uses `PreparedStatement` always (never string-concatenated SQL).
- **Model**: plain classes with private fields, constructor, getters, setters. No SQL, no UI.

## 5. OOP & Design Patterns (where each one lives)
| Concept | Where |
|---|---|
| **Inheritance** | `User` (abstract: id, name, email, passwordHash) -> `Student`, `Teacher`, `Admin` |
| **Aggregation** | `Course` has a list of enrolled `Student`s (students can exist without the course) |
| **Composition** | `Course` owns its `Assessment`s (assessment cannot exist without a course) |
| **Strategy** | `WarningStrategy` interface -> `AttendanceWarningStrategy`, `LowMarksWarningStrategy`, `MarksDeclineWarningStrategy` |
| **Observer** | `AlertManager` (subject) notifies `TeacherAlertObserver` and `StudentAlertObserver` when an alert is created |
| **Factory** | `UserFactory.createUser(role, ...)` returns Student / Teacher / Admin |
| **Singleton** | `DatabaseConnection.getInstance()` |
| **DAO** | every `*DAO` class |

`WarningStrategy` interface:
```java
public interface WarningStrategy {
    // returns an Alert if the student is at risk, otherwise null
    Alert check(Student student, Course course);
}
```

## 6. Early Warning Rules
| Rule | Condition | Alert level |
|---|---|---|
| Low attendance | attendance % < 75 | WARNING |
| Critical attendance | attendance % < 60 | CRITICAL |
| Low marks | average marks % < 50 | AT_RISK |
| Marks decline | last 3 assessments strictly decreasing | ALERT |

Keep thresholds as named constants (e.g. `MINIMUM_ATTENDANCE_PERCENT = 75`) at the top of each strategy class. Do not hardcode numbers inside methods.
`WarningService` loops over a `List<WarningStrategy>`, collects alerts, saves them with `AlertDAO`, then calls `AlertManager.notifyObservers(alert)`.

## 7. Database (SQLite)
- DB file: `data/student_performance.db` (create the `data/` folder in code if missing).
- JDBC URL: `jdbc:sqlite:data/student_performance.db`
- `DatabaseConnection` (Singleton) returns the `Connection`. On app start it runs `schema.sql` (all statements use `CREATE TABLE IF NOT EXISTS`) and then `seed.sql` only if the `users` table is empty.
- Enable foreign keys: `PRAGMA foreign_keys = ON;` after connecting.

Tables: `users` (id, name, email, password_hash, role), `students` (user_id, roll_number, department, semester), `teachers` (user_id, department), `courses` (id, code, name, credit_hours, teacher_id), `enrollments` (id, student_id, course_id), `attendance` (id, enrollment_id, class_date, status PRESENT/ABSENT), `assessments` (id, course_id, title, type, total_marks, weight_percent), `grades` (id, enrollment_id, assessment_id, obtained_marks), `alerts` (id, student_id, course_id, level, message, created_at, is_read).

Seed data: one Admin (`admin@sptews.com` / password `admin123`, stored as SHA-256 hash), 2 teachers, 5 students, 2 courses, sample attendance and marks (so at least one student triggers a warning during the demo).

## 8. UI Rules (JavaFX)
- Every screen = one `.fxml` file + one controller class with the matching name (`students.fxml` <-> `StudentController`).
- FXML root declares `fx:controller="com.studentperformance.controller.XController"`.
- Every control that Java needs has an `fx:id`; buttons use `onAction="#handleXxx"`; the controller uses `@FXML` on fields and handler methods.
- Load screens only through `SceneNavigator.switchTo("fxml/students.fxml")` (wraps `FXMLLoader`), so `Main.java` stays tiny.
- Styling only in `css/style.css` using style classes (`styleClass="primary-button"`). No inline styles unless unavoidable.
- Screens: Login -> Dashboard (sidebar buttons) -> Students, Courses, Teachers, Attendance, Marks, Alerts, Reports. Tables use `TableView`; forms use `TextField`, `ComboBox`, `DatePicker`.
- Role access: Admin sees everything; Teacher sees courses, attendance, marks, alerts; Student sees only own performance and alerts.
- Show errors with `Alert` (JavaFX dialog), never with `System.out`/stack traces only.

## 9. Code Style (must be easy to explain)
- Keep code **simple and readable**: plain `for` loops and `if` statements. Avoid streams, advanced lambdas, generics tricks, reflection, `var`, records, and sealed classes.
- **Meaningful names**: `calculateAttendancePercentage`, `findStudentsByCourseId`, `attendanceRecords`. Never `x`, `temp`, `data1`, `doStuff`.
- Classes in PascalCase, methods/variables in camelCase, constants in UPPER_SNAKE_CASE.
- Every class starts with a 2-3 line comment: **what it does** and **which layer/pattern** it belongs to.
- Short comment above any non-obvious logic. Methods stay under ~30 lines.
- Handle exceptions with a clear message; never swallow them silently.
- No unused code, no TODO placeholders, no fake/mock data in production classes.

## 10. Build Order (do one phase at a time, then stop and report)
1. `pom.xml` (dependencies + javafx-maven-plugin with `mainClass = com.studentperformance.Main`), `Main.java` showing the login screen. Verify `mvn clean javafx:run` works.
2. `schema.sql`, `seed.sql`, `DatabaseConnection`, `PasswordUtil`. Verify the DB file is created.
3. Models (`User` hierarchy, `UserFactory`, others) and DAOs.
4. Services (student, course, teacher, attendance, performance, login).
5. Login screen + Dashboard + `SceneNavigator`.
6. Student, Course, Teacher CRUD screens.
7. Attendance and Marks screens.
8. Strategy classes, `WarningService`, Observer classes, Alerts screen.
9. Reports screen + `CsvExporter`.
10. JUnit tests for the strategies and `PerformanceService`.

After each phase: list the files created, say how to run/test it, and wait for the user's go-ahead.

## 11. Anti-Hallucination Checklist
- Only use classes from the JDK, JavaFX, JDBC, sqlite-jdbc, JUnit 5. If unsure an API exists, do not use it. Ask.
- Do not rename packages, files or classes from Section 3.
- Do not change the stack, Java version or architecture.
- Do not generate partial code with "...rest of the code". Always output **complete files**.
- Make minimal, targeted edits when fixing bugs; do not rewrite unrelated files.
- Never claim something works unless you actually ran it. State what was and was not tested.
- If a requirement is unclear or conflicts with this file, stop and ask the user.

