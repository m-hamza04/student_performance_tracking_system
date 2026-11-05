# Student Performance Tracking & Early Warning System (SPTEWS)

Desktop application built with Java 21, JavaFX 21, and SQLite for tracking student attendance, grades, and academic performance, with automated early warning alerts for students at risk.

Developed for **CT-263 Object-Oriented Analysis & Design (OOAD)**.

---

## 🛠️ Tech Stack & Constraints
- **Language:** Java 21
- **UI:** JavaFX 21 (FXML + Scene Builder + CSS)
- **Database:** SQLite via JDBC (`sqlite-jdbc`)
- **Build Tool:** Apache Maven
- **Password Security:** Plain SHA-256 via `java.security.MessageDigest`

---

## 🏗️ Architecture & Layered Design
The system follows a strict layered architecture:
```
FXML + CSS  ──>  Controller  ──>  Service  ──>  DAO  ──>  SQLite Database
```
- **Presentation Layer (FXML & CSS):** `resources/fxml/` and `resources/css/style.css`
- **Controller Layer:** Handles UI events and delegates strictly to Services
- **Service Layer:** Business rules, warning calculations, and metric aggregations
- **DAO Layer:** SQLite queries utilizing `PreparedStatement` exclusively
- **Model Layer:** Encapsulated domain entities

---

## 📐 Object-Oriented Principles & Design Patterns
| Pattern / OOP Concept | Implementation Location | Purpose |
|-----------------------|-------------------------|---------|
| **Inheritance** | `User` (abstract) $\rightarrow$ `Student`, `Teacher`, `Admin` | Common user identity and authentication base |
| **Aggregation** | `Course` $\rightarrow$ `Student` list | Students exist independently of course enrollments |
| **Composition** | `Course` owns `Assessment` items | Assessments cannot exist without a parent course |
| **Strategy Pattern** | `WarningStrategy` $\rightarrow$ `AttendanceWarningStrategy`, `LowMarksWarningStrategy`, `MarksDeclineWarningStrategy` | Interchangeable risk evaluation algorithms |
| **Observer Pattern** | `AlertManager` (Subject) $\rightarrow$ `TeacherAlertObserver`, `StudentAlertObserver` | Decoupled notification dispatch upon warning creation |
| **Factory Pattern** | `UserFactory.createUser(role, ...)` | Centralized polymorphic instantiation of user roles |
| **Singleton Pattern**| `DatabaseConnection.getInstance()` | Single shared connection pool & schema bootstrapper |
| **DAO Pattern** | `*DAO` classes in `com.studentperformance.dao` | Complete separation of SQL data access from logic |

---

## ⚠️ Early Warning Rules
1. **Critical Attendance Alert (`CRITICAL`):** Overall attendance falls below **60%**.
2. **Low Attendance Warning (`WARNING`):** Attendance falls below **75%**.
3. **Low Marks Alert (`AT_RISK`):** Average assessment performance is below **50%**.
4. **Academic Decline Alert (`ALERT`):** Last 3 consecutive assessments exhibit strictly decreasing percentages.

---

## 🚀 How to Run the Application

### Prerequisites
- JDK 21+ installed and configured on your `PATH`.
- Apache Maven installed and configured.

### Build and Launch
From the project root directory, run:
```bash
mvn clean compile javafx:run
```

### Pre-seeded Credentials
| Role | Email | Password |
|------|-------|----------|
| **Administrator** | `admin@sptews.com` | `admin123` |
| **Teacher (CS)** | `sarah@sptews.com` | `teacher123` |
| **Teacher (Math)**| `ahmed@sptews.com` | `teacher123` |
| **Student (At-Risk)** | `ali@sptews.com` | `student123` |
| **Student** | `fatima@sptews.com` | `student123` |
