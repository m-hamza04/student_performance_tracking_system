# CT-263: Object-Oriented Analysis & Design (OOAD)
## Course Project Report (CCA & CCP)

---

# STUDENT PERFORMANCE TRACKING & EARLY WARNING SYSTEM (SPTEWS)

**Course Code:** CT-263  
**Course Title:** Object-Oriented Analysis & Design  
**Assessment Component:** Continuous Cognitive Assessment (CCA) & Complex Cognitive Project (CCP)  
**Academic Term:** 2024–2025  

---

## TABLE OF CONTENTS
1. [Introduction](#1-introduction)
   - 1.1 Background
   - 1.2 Relevance and Motivation
2. [Objectives](#2-objectives)
   - 2.1 General Objective
   - 2.2 Specific Technical & Functional Objectives
3. [Problem Statement](#3-problem-statement)
   - 3.1 Existing Challenges
   - 3.2 Proposed Solution
4. [Methodology & System Architecture](#4-methodology--system-architecture)
   - 4.1 System Architectural Paradigm (Strict Layered Architecture)
   - 4.2 Object-Oriented Programming (OOP) Principles
   - 4.3 Design Patterns Implementation
   - 4.4 Comprehensive UML Diagrams (With Draw.io / PlantUML Code)
     - 4.4.1 Use Case Diagram
     - 4.4.2 Activity Diagram
     - 4.4.3 Class Diagram
     - 4.4.4 Object Diagram
     - 4.4.5 Component Diagram
     - 4.4.6 Sequence Diagram
     - 4.4.7 Communication Diagram
     - 4.4.8 Deployment Diagram
5. [Results & Implementation Outcomes](#5-results--implementation-outcomes)
   - 5.1 System Workflow & Functional Modules
   - 5.2 Graphical User Interface (Screenshots Placeholders)
   - 5.3 Early Warning Alert Generation & Verification
   - 5.4 Test Cases & Verification Scenarios
6. [Conclusion & Learning Outcomes](#6-conclusion--learning-outcomes)
   - 6.1 Project Summary
   - 6.2 Key OOAD Insights & Professional Takeaways
7. [References](#7-references)

---

## 1. INTRODUCTION

### 1.1 Background
In contemporary higher education institutions, academic performance monitoring has traditionally operated under a **post-mortem evaluation model**. Students attend lectures, sit for midterm evaluations, submit assignments, and take final examinations, with cumulative performance metrics compiled only at the conclusion of the academic semester. 

Under this reactive model, academic departments, instructors, and student advisors identify academic failure, persistent absenteeism, and performance drops long after remedial interventions could have yielded positive outcomes. By the time a student is officially placed on academic probation or deemed ineligible to sit for final examinations due to attendance shortfalls, the critical window for mentorship, tutoring, and course correction has already lapsed.

The **Student Performance Tracking & Early Warning System (SPTEWS)** is an automated desktop platform designed to fundamentally shift educational monitoring from **reactive compilation** to **proactive early intervention**. Built using standard Java 21, JavaFX 21, and SQLite database connectivity, SPTEWS continuously monitors attendance ratios and assessment scores as they are recorded throughout the term. When predetermined risk criteria are met, the system automatically dispatches real-time early warning notifications to course instructors and academic administrators, identifying at-risk candidates before terminal failure occurs.

### 1.2 Relevance and Motivation
The design and realization of SPTEWS directly align with the core pedagogical goals of **CT-263 Object-Oriented Analysis & Design (OOAD)**:
- **Application of Solid OOP Tenets:** Demonstrating inheritance hierarchies, object encapsulation, polymorphic interfaces, aggregation, and tight composition in a tangible domain model.
- **Enterprise Design Patterns:** Implementing established GoF (Gang of Four) behavioral, creational, and structural design patterns—specifically **Strategy, Observer, Factory Method, Singleton, and Data Access Object (DAO)**—to decouple business algorithms from presentation and persistence layers.
- **Visual System Modeling:** Translating software requirements into standard Unified Modeling Language (UML) structural and behavioral diagrams that faithfully mirror the implemented codebase.

---

## 2. OBJECTIVES

### 2.1 General Objective
To analyze, model, design, and implement an extensible, decoupled, and robust desktop software system that tracks student academic progression, calculates attendance percentages and marks aggregates, and proactively flags at-risk students using automated algorithmic strategies and decoupled event observers.

### 2.2 Specific Technical & Functional Objectives
1. **Architectural Decoupling:** Establish a strict, non-cyclic layered architecture:
   $$\text{Presentation (FXML + CSS)} \longrightarrow \text{Controller} \longrightarrow \text{Service} \longrightarrow \text{DAO} \longrightarrow \text{SQLite Database}$$
   Ensuring that controllers never execute SQL directly, services never touch UI controls, and models remain pure plain Java objects (POJOs).
2. **Object-Oriented Design Demonstration:**
   - **Inheritance:** An abstract `User` superclass extended by concrete `Student`, `Teacher`, and `Admin` subclasses.
   - **Aggregation:** A `Course` aggregating a list of `Student` instances (students exist independently of whether a course exists).
   - **Composition:** A `Course` tightly composing its constituent `Assessment` entities (assessments cannot exist without their parent course).
3. **Design Pattern Realization:**
   - **Singleton:** Provide a single, globally accessible, thread-safe instance of `DatabaseConnection` handling schema bootstrapping and connection reuse.
   - **Factory Method:** Utilize `UserFactory` to dynamically instantiate concrete `User` subtypes based on discriminator role strings.
   - **Strategy Pattern:** Model early warning rules through a common `WarningStrategy` interface, permitting runtime pluggability of `AttendanceWarningStrategy` and `LowMarksWarningStrategy`.
   - **Observer Pattern:** Maintain an `AlertManager` subject that broadcasts freshly generated alerts to concrete observers (`TeacherAlertObserver`, `StudentAlertObserver`) without tight coupling.
   - **Data Access Object (DAO):** Encapsulate all raw JDBC SQL statements inside dedicated DAO classes utilizing prepared statements exclusively to prevent SQL injection vulnerabilities.
4. **Early Warning Automation:** Provide automatic categorization of risk levels:
   - **WARNING:** Attendance rate strictly below $75.0\%$.
   - **AT_RISK:** Cumulative weighted assessment average strictly below $50.0\%$.
5. **Reporting & Analytics:** Provide real-time view-only summary and breakdown tables detailing attendance percentages, average scores, and active warnings per student and course.

---

## 3. PROBLEM STATEMENT

### 3.1 Existing Challenges
Academic administration in traditional university departments encounters three critical bottlenecks:
1. **Fragmented & Manual Record-Keeping:** Attendance registers and grade sheets are maintained in disparate spreadsheets or paper ledgers. Cross-referencing attendance deficiency with assessment grades requires manual collation.
2. **Delayed Intervention (The Post-Mortem Dilemma):** Faculty identify underperforming students only when compiling final semester transcripts. At that juncture, institutional regulations mandate failure or course repetition, inflating dropout rates.
3. **Rigid, Monolithic Software Architectures:** Existing academic software often blurs the lines between presentation logic, business calculations, and database access. Modifying grading policies or alerting rules requires invasive refactoring across the entire codebase.

### 3.2 Proposed Solution
The **Student Performance Tracking & Early Warning System** resolves these issues by providing:
- A centralized SQLite transactional repository with enforced foreign key integrity (`PRAGMA foreign_keys = ON;`).
- Automated, continuous warning rule evaluation that triggers the moment an attendance sheet or assessment score is submitted.
- Pluggable Strategy objects allowing academic thresholds to be updated in single constants without altering database or UI controllers.
- An intuitive JavaFX graphical interface providing administrators and instructors immediate visual cues regarding student risk statuses.

---

## 4. METHODOLOGY & SYSTEM ARCHITECTURE

### 4.1 System Architectural Paradigm (Strict Layered Architecture)

The system adheres strictly to a 5-layer separation-of-concerns pattern:

```
+-------------------------------------------------------------+
|               1. Presentation Layer (UI)                    |
|          FXML XML Markup + style.css Styling                |
+-------------------------------------------------------------+
                              | (FXML Events)
                              v
+-------------------------------------------------------------+
|               2. Controller Layer (JavaFX)                  |
|  LoginController, DashboardController, StudentController,   |
|  CourseController, AttendanceController, MarksController,   |
|  AlertController, ReportController                          |
+-------------------------------------------------------------+
                              | (Service Invocations)
                              v
+-------------------------------------------------------------+
|               3. Business Service Layer                     |
|  LoginService, StudentService, CourseService,               |
|  AttendanceService, PerformanceService, WarningService,     |
|  ReportService                                              |
|                                                             |
|  Patterns: Strategy Pattern, Observer Pattern               |
+-------------------------------------------------------------+
                              | (Entity & Query Requests)
                              v
+-------------------------------------------------------------+
|               4. Data Access Object (DAO) Layer             |
|  UserDAO, StudentDAO, TeacherDAO, CourseDAO,                |
|  EnrollmentDAO, AttendanceDAO, AssessmentDAO, GradeDAO,     |
|  AlertDAO                                                   |
+-------------------------------------------------------------+
                              | (JDBC PreparedStatements)
                              v
+-------------------------------------------------------------+
|               5. Persistence Layer (SQLite Database)        |
|  student_performance.db (Schema & Foreign Key Cascades)     |
+-------------------------------------------------------------+
```

---

### 4.2 Object-Oriented Programming (OOP) Principles

| OOP Concept | Project Implementation | Code Evidence |
|---|---|---|
| **Inheritance** | Base class `User` represents generic identity (`id, name, email, passwordHash, role`). Extended by `Student`, `Teacher`, and `Admin`. | `public class Student extends User { ... }` |
| **Polymorphism** | Strategies (`AttendanceWarningStrategy`, `LowMarksWarningStrategy`) implement `WarningStrategy.check()`. `WarningService` evaluates a polymorphic list `List<WarningStrategy>`. | `for (WarningStrategy strategy : strategies) { Alert a = strategy.check(student, course); }` |
| **Encapsulation** | All entity fields are declared `private` with explicit public getters and setters. Data mutations are guarded. | `private double obtainedMarks; public double getObtainedMarks() { ... }` |
| **Aggregation** | A `Course` maintains a collection of enrolled `Student` objects. If a Course is deleted, the Student records remain intact. | `public class Course { private List<Student> enrolledStudents; ... }` |
| **Composition** | A `Course` owns its `Assessment` objects. An assessment represents a constituent deliverable of a specific course and cannot exist without it. | `public class Course { private List<Assessment> assessments; ... }` (Cascaded on course deletion) |

---

### 4.3 Design Patterns Implementation

#### 1. Singleton Pattern (`DatabaseConnection`)
- **Intent:** Ensure that one and only one instance of the SQLite database connection exists throughout the runtime of the application.
- **Location:** `com.studentperformance.util.DatabaseConnection`
- **Implementation Highlights:** Private constructor, static synchronization, automated execution of `schema.sql` and `seed.sql` on initialization, enabling SQLite foreign keys (`PRAGMA foreign_keys = ON;`).

#### 2. Factory Method Pattern (`UserFactory`)
- **Intent:** Centralize and decouple the instantiation of `User` subclasses based on discriminator parameters.
- **Location:** `com.studentperformance.factory.UserFactory`
- **Implementation Highlights:** `UserFactory.createUser("STUDENT", id, name, email, hash, rollNo, dept, sem)` abstracts direct subclass instantiation away from DAOs and services.

#### 3. Strategy Pattern (`WarningStrategy`)
- **Intent:** Define a family of interchangeable risk-checking algorithms, encapsulate each one, and make them interchangeable without modifying the client context (`WarningService`).
- **Location:** `com.studentperformance.strategy`
- **Implementation Highlights:**
  - `WarningStrategy` interface defining `Alert check(Student student, Course course);`
  - `AttendanceWarningStrategy`: Triggers `WARNING` if attendance $< 75\%$.
  - `LowMarksWarningStrategy`: Triggers `AT_RISK` if average marks score $< 50\%$.

#### 4. Observer Pattern (`AlertManager` & `AlertObserver`)
- **Intent:** Establish a one-to-many dependency between an event-monitoring subject and multiple listening notification handlers.
- **Location:** `com.studentperformance.observer`
- **Implementation Highlights:**
  - Subject: `AlertManager` (`addObserver`, `removeObserver`, `notifyObservers`).
  - Observers: `TeacherAlertObserver` (updates course dashboard views), `StudentAlertObserver` (generates automated student intervention notifications).

#### 5. Data Access Object (DAO) Pattern
- **Intent:** Completely isolate the domain logic from the underlying SQL queries and JDBC database driver mechanics.
- **Location:** `com.studentperformance.dao`
- **Implementation Highlights:** Each database table maps to an independent DAO (`UserDAO`, `StudentDAO`, `CourseDAO`, etc.) using strictly parameterized `PreparedStatement` calls.

---

### 4.4 Comprehensive UML Diagrams (With Draw.io / PlantUML Code)

Below are the 8 standard UML diagrams required for the CT-263 OOAD specification. Each diagram includes **the exact PlantUML code** which can be directly imported into **Draw.io** (via `Arrange` $\rightarrow$ `Insert` $\rightarrow$ `Advanced` $\rightarrow$ `PlantUML`), accompanied by an image placeholder for your printed report.

---

#### 4.4.1 Use Case Diagram
**Description:** Illustrates the functional boundaries and interactions between system actors (Administrator, Teacher, Student) and the primary use cases provided by the system.

```plantuml
@startuml
skinparam actorStyle awesome
left to right direction

actor "Administrator" as Admin
actor "Teacher" as Teacher
actor "Student" as Student

rectangle "Student Performance Tracking & Early Warning System" {
    usecase "Login & Authenticate" as UC_Login
    usecase "Manage Student Records" as UC_ManageStudents
    usecase "Manage Course Catalog" as UC_ManageCourses
    usecase "Enroll Student in Course" as UC_Enroll
    usecase "Mark Daily Attendance" as UC_Attendance
    usecase "Record Assessment Marks" as UC_Marks
    usecase "Run Early Warning Check" as UC_Warning
    usecase "View Risk Alerts" as UC_ViewAlerts
    usecase "View Performance Reports" as UC_Reports
    usecase "Receive Alert Notification" as UC_Notify
}

Admin --> UC_Login
Admin --> UC_ManageStudents
Admin --> UC_ManageCourses
Admin --> UC_Enroll
Admin --> UC_Warning
Admin --> UC_ViewAlerts
Admin --> UC_Reports

Teacher --> UC_Login
Teacher --> UC_Attendance
Teacher --> UC_Marks
Teacher --> UC_Warning
Teacher --> UC_ViewAlerts
Teacher --> UC_Reports
Teacher --> UC_Notify

Student --> UC_Login
Student --> UC_ViewAlerts
Student --> UC_Reports
Student --> UC_Notify

UC_Attendance ..> UC_Warning : <<include>>
UC_Marks ..> UC_Warning : <<include>>
UC_Warning ..> UC_Notify : <<include>>
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                     [PASTE DRAW.IO USE CASE DIAGRAM IMAGE HERE]                    |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.1: System Use Case Diagram
```

---

#### 4.4.2 Activity Diagram (Early Warning Rule Evaluation)
**Description:** Models the workflow when attendance or grades are recorded, depicting the evaluation of early warning rules and subsequent observer notifications.

```plantuml
@startuml
start
:Instructor Submits Attendance or Marks;
:Validate Input Boundaries;
if (Data Valid?) then (yes)
    :Persist Records via DAO;
    :Invoke WarningService.checkStudent();
    :Retrieve Student Enrollment and Metrics;
    
    fork
        :Execute AttendanceWarningStrategy;
        if (Attendance % < 75.0%?) then (yes)
            :Instantiate WARNING Alert;
        else (no)
            :Null Alert;
        endif
    fork again
        :Execute LowMarksWarningStrategy;
        if (Average Marks % < 50.0%?) then (yes)
            :Instantiate AT_RISK Alert;
        else (no)
            :Null Alert;
        endif
    end fork

    if (Any Risk Alert Generated?) then (yes)
        :Persist Alert in Database via AlertDAO;
        :AlertManager.notifyObservers(alert);
        fork
            :TeacherAlertObserver Logs Instructor Dashboard Alert;
        fork again
            :StudentAlertObserver Dispatches Student Warning Notice;
        end fork
    else (no)
        :Student Status Remains Normal;
    endif
    :Refresh User Interface Table Views;
else (no)
    :Display JavaFX Error Dialog;
endif
stop
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                     [PASTE DRAW.IO ACTIVITY DIAGRAM IMAGE HERE]                    |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.2: Activity Diagram for Early Warning Rule Evaluation
```

---

#### 4.4.3 Class Diagram
**Description:** Structural diagram demonstrating the domain models, inheritance hierarchies (`User` $\rightarrow$ `Student`, `Teacher`, `Admin`), aggregation (`Course` $\diamond$-- `Student`), composition (`Course` *-- `Assessment`), Strategy pattern, and Observer pattern.

```plantuml
@startuml
skinparam classAttributeIconSize 0

abstract class User {
    - id : int
    - name : String
    - email : String
    - passwordHash : String
    - role : String
    + getId() : int
    + getName() : String
    + getEmail() : String
    + getRole() : String
}

class Student {
    - rollNumber : String
    - department : String
    - semester : int
    + getRollNumber() : String
    + getDepartment() : String
    + getSemester() : int
}

class Teacher {
    - department : String
    + getDepartment() : String
}

class Admin {
}

User <|-- Student
User <|-- Teacher
User <|-- Admin

class Course {
    - id : int
    - code : String
    - name : String
    - creditHours : int
    - teacherId : int
    + addAssessment(a : Assessment) : void
    + getAssessments() : List<Assessment>
    + getEnrolledStudents() : List<Student>
}

class Assessment {
    - id : int
    - courseId : int
    - title : String
    - totalMarks : double
}

class Attendance {
    - id : int
    - enrollmentId : int
    - classDate : String
    - status : String
}

class Grade {
    - id : int
    - enrollmentId : int
    - assessmentId : int
    - obtainedMarks : double
}

class Alert {
    - id : int
    - studentId : int
    - courseId : int
    - level : String
    - message : String
    - createdAt : String
    - read : boolean
}

Course "1" *-- "0..*" Assessment : Composition
Course "0..*" o-- "0..*" Student : Aggregation

interface WarningStrategy {
    + check(student : Student, course : Course) : Alert
}

class AttendanceWarningStrategy implements WarningStrategy {
    + {static} MINIMUM_ATTENDANCE_PERCENT : double = 75.0
    + check(student : Student, course : Course) : Alert
}

class LowMarksWarningStrategy implements WarningStrategy {
    + {static} MINIMUM_MARKS_PERCENT : double = 50.0
    + check(student : Student, course : Course) : Alert
}

interface AlertObserver {
    + onAlertCreated(alert : Alert) : void
}

class TeacherAlertObserver implements AlertObserver {
    + onAlertCreated(alert : Alert) : void
}

class StudentAlertObserver implements AlertObserver {
    + onAlertCreated(alert : Alert) : void
}

class AlertManager {
    - observers : List<AlertObserver>
    + addObserver(observer : AlertObserver) : void
    + notifyObservers(alert : Alert) : void
}

class WarningService {
    - strategies : List<WarningStrategy>
    - alertManager : AlertManager
    + checkStudent(student : Student, course : Course) : List<Alert>
    + runAllWarningChecks() : void
}

WarningService o-- WarningStrategy
WarningService --> AlertManager
AlertManager o-- AlertObserver
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                      [PASTE DRAW.IO CLASS DIAGRAM IMAGE HERE]                      |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.3: Complete System Class Diagram
```

---

#### 4.4.4 Object Diagram (Runtime Instance Snapshot)
**Description:** Illustrates the actual runtime object graph during execution when student `Ali Hassan` triggers a warning alert in course `CS-301`.

```plantuml
@startuml
object "adminUser : Admin" as admin {
    id = 1
    name = "System Admin"
    email = "admin@sptews.com"
    role = "ADMIN"
}

object "instructor : Teacher" as teacher {
    id = 2
    name = "Dr. Sarah Johnson"
    email = "sarah@sptews.com"
    department = "Computer Science"
}

object "studentAli : Student" as student {
    id = 4
    name = "Ali Hassan"
    rollNumber = "CS-2024-001"
    department = "Computer Science"
    semester = 3
}

object "ooadCourse : Course" as course {
    id = 1
    code = "CS-301"
    name = "Object-Oriented Analysis and Design"
    creditHours = 3
    teacherId = 2
}

object "quiz1 : Assessment" as quiz {
    id = 1
    courseId = 1
    title = "Quiz 1"
    totalMarks = 10.0
}

object "midtermExam : Assessment" as midterm {
    id = 2
    courseId = 1
    title = "Midterm Exam"
    totalMarks = 50.0
}

object "enrollment1 : Enrollment" as enroll {
    id = 1
    studentId = 4
    courseId = 1
}

object "criticalAlert : Alert" as alert1 {
    id = 101
    studentId = 4
    courseId = 1
    level = "WARNING"
    message = "Low attendance: 50.0% in CS-301"
    read = false
}

object "lowMarksAlert : Alert" as alert2 {
    id = 102
    studentId = 4
    courseId = 1
    level = "AT_RISK"
    message = "Low marks: Average score is 33.3% in CS-301"
    read = false
}

course ..> student : Enrolled
course *-- quiz
course *-- midterm
enroll --> student
enroll --> course
alert1 --> student
alert2 --> student
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                     [PASTE DRAW.IO OBJECT DIAGRAM IMAGE HERE]                      |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.4: Runtime Object Diagram Snapshot
```

---

#### 4.4.5 Component Diagram
**Description:** Illustrates the software modules, compilation units, database files, and their explicit dependencies.

```plantuml
@startuml
skinparam componentStyle uml2

package "User Interface (Presentation Component)" {
    [FXML Layout Views] as FXML
    [CSS Stylesheet (style.css)] as CSS
    [SceneNavigator Utility] as Nav
}

package "Controller Component" {
    [LoginController] as C_Login
    [DashboardController] as C_Dash
    [StudentController] as C_Student
    [CourseController] as C_Course
    [AttendanceController] as C_Att
    [MarksController] as C_Marks
    [AlertController] as C_Alert
    [ReportController] as C_Rep
}

package "Business Services Component" {
    [LoginService] as S_Login
    [StudentService] as S_Student
    [CourseService] as S_Course
    [AttendanceService] as S_Att
    [PerformanceService] as S_Perf
    [WarningService] as S_Warn
    [ReportService] as S_Rep
    [Strategy Modules] as Strategies
    [Observer Notification Hub] as Observers
}

package "Data Access Component (DAO)" {
    [StudentDAO] as D_Student
    [CourseDAO] as D_Course
    [AttendanceDAO] as D_Att
    [GradeDAO] as D_Grade
    [AlertDAO] as D_Alert
    [UserDAO] as D_User
    [DatabaseConnection Singleton] as DBConn
}

database "SQLite Database Engine" {
    [student_performance.db] as SQLiteDB
}

FXML ..> C_Login
FXML ..> C_Dash
FXML ..> C_Student
CSS ..> FXML

C_Login --> S_Login
C_Dash --> S_Warn
C_Student --> S_Student
C_Att --> S_Att
C_Marks --> S_Perf
C_Rep --> S_Rep

S_Warn --> Strategies
S_Warn --> Observers
S_Student --> D_Student
S_Att --> D_Att
S_Perf --> D_Grade
S_Warn --> D_Alert
S_Login --> D_User

D_Student --> DBConn
D_Course --> DBConn
D_Att --> DBConn
D_Grade --> DBConn
D_Alert --> DBConn
D_User --> DBConn

DBConn --> SQLiteDB : JDBC SQLite Driver
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                    [PASTE DRAW.IO COMPONENT DIAGRAM IMAGE HERE]                    |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.5: Software Component Diagram
```

---

#### 4.4.6 Sequence Diagram (Attendance Submission & Warning Generation)
**Description:** Demonstrates the chronological sequence of method calls across UI, Controller, Service, Strategy, Observer, and DAO layers during an attendance save event.

```plantuml
@startuml
autonumber
actor "Instructor" as User
boundary "Attendance View (FXML)" as UI
control "AttendanceController" as Controller
participant "AttendanceService" as AttService
participant "WarningService" as WarnService
participant "AttendanceWarningStrategy" as Strategy
participant "AlertManager" as Subject
participant "TeacherAlertObserver" as Obs
entity "AlertDAO" as DAO
database "SQLite DB" as DB

User -> UI : Click "Save Attendance"
UI -> Controller : handleSave()
Controller -> AttService : markAttendance(attendance)
AttService -> DB : INSERT / UPDATE attendance record

Controller -> WarnService : runAllWarningChecks()
loop For each enrolled Student & Course
    WarnService -> Strategy : check(student, course)
    activate Strategy
    Strategy -> DB : SELECT attendance percentage
    Strategy --> WarnService : return Alert (WARNING)
    deactivate Strategy

    opt Alert != null
        WarnService -> DAO : save(alert)
        DAO -> DB : INSERT INTO alerts VALUES (...)
        WarnService -> Subject : notifyObservers(alert)
        Subject -> Obs : onAlertCreated(alert)
        Obs -> User : Display Console & UI Notification
    end
end

Controller --> UI : Show Confirmation Dialog
UI --> User : "Attendance Saved and Warnings Updated"
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                     [PASTE DRAW.IO SEQUENCE DIAGRAM IMAGE HERE]                    |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.6: Sequence Diagram for Warning Rule Triggering
```

---

#### 4.4.7 Communication Diagram (Object Collaboration)
**Description:** Depicts the spatial organization and message numbering among collaborating instances when an early warning check is conducted.

```plantuml
@startuml
skinparam componentStyle uml2

rectangle "1: runAllWarningChecks()" as C1
rectangle "WarningService" as WS
rectangle "AttendanceWarningStrategy" as Strat
rectangle "AlertDAO" as ADAO
rectangle "AlertManager" as AM
rectangle "TeacherAlertObserver" as Obs

WS <-left- C1 : 1: invoke
WS -right-> Strat : 1.1: check(student, course)
Strat --> WS : 1.2: return alert
WS --> ADAO : 1.3: save(alert)
WS --> AM : 1.4: notifyObservers(alert)
AM --> Obs : 1.4.1: onAlertCreated(alert)
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                   [PASTE DRAW.IO COMMUNICATION DIAGRAM IMAGE HERE]                 |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.7: Object Communication Diagram
```

---

#### 4.4.8 Deployment Diagram
**Description:** Visualizes the hardware execution node (Client Desktop PC), operating system, Java Runtime Environment (JRE 21), JavaFX runtime modules, and the embedded SQLite database file.

```plantuml
@startuml
node "Client Workstation (PC / Laptop)" <<Device>> {
    node "Host OS (Windows / Linux / macOS)" {
        artifact "Apache Maven Build Tool"
        node "Java Runtime Environment (JRE 21)" {
            artifact "OpenJFX 21 SDK" as JavaFX
            artifact "SPTEWS Application (JAR)" as App {
                component "FXML Presentation Engine"
                component "Java Controller & Business Logic"
                component "SQLite JDBC Driver (3.45.1)"
            }
        }
        node "File System" {
            file "data/student_performance.db" <<SQLite File>>
            file "schema.sql & seed.sql"
        }
    }
}

App ..> JavaFX : executes via
App ..> "data/student_performance.db" : Reads & Writes via JDBC
@enduml
```

```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                    [PASTE DRAW.IO DEPLOYMENT DIAGRAM IMAGE HERE]                   |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 4.8: System Deployment Diagram
```

---

## 5. RESULTS & IMPLEMENTATION OUTCOMES

### 5.1 System Workflow & Functional Modules
The developed system successfully compiles under JDK 21 using `mvn clean javafx:run` without requiring third-party enterprise frameworks. The operational workflow encompasses:
1. **Authentication:** Role-based access validation comparing salted SHA-256 password digests.
2. **Dashboard Overview:** Dynamic metric cards displaying student counts, course totals, instructor counts, and live active warning indicators.
3. **Student Profile Management:** Full CRUD capabilities with roll-number validation and automatic user account provisioning via `UserFactory`.
4. **Course & Enrollment Management:** Association of students to courses maintaining aggregation principles.
5. **Class Attendance Capture:** Direct recording of presence/absence with automated percentage computation.
6. **Assessment Grade Entry:** Real-time computation of student marks against defined totals.
7. **Early Warning Center:** Central table highlighting students whose attendance falls below $75\%$ or whose average grade falls below $50\%$.
8. **View-Only Reports:** Dynamic multi-column summary views detailing student progression.

---

### 5.2 Graphical User Interface (Screenshots Placeholders)

Below are the designated spaces to paste your application screen captures.

#### Screen 1: Login & Authentication
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                         [PASTE LOGIN SCREENSHOT HERE]                              |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.1: Login Screen (email, password, role authentication)
```

#### Screen 2: System Dashboard
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                       [PASTE DASHBOARD SCREENSHOT HERE]                            |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.2: Main Dashboard showing real-time summary metric cards and early warnings
```

#### Screen 3: Student Management
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                   [PASTE STUDENT MANAGEMENT SCREENSHOT HERE]                       |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.3: Student Management Screen (CRUD operations, table view, search field)
```

#### Screen 4: Course Management & Enrolment
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                   [PASTE COURSE MANAGEMENT SCREENSHOT HERE]                        |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.4: Course Management Screen illustrating student course enrollments
```

#### Screen 5: Daily Attendance Tracking
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                      [PASTE ATTENDANCE SCREENSHOT HERE]                            |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.5: Class Attendance Tracking with status toggle and instant warning scan
```

#### Screen 6: Marks & Assessment Grades
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                        [PASTE MARKS SCREENSHOT HERE]                               |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.6: Marks Management with assessment creation and grade submission
```

#### Screen 7: Early Warning Alerts View
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                       [PASTE ALERTS SCREENSHOT HERE]                               |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.7: Alerts Screen detailing triggered Warning and At-Risk alerts with timestamps
```

#### Screen 8: Performance Analytics Report (View-Only)
```
+------------------------------------------------------------------------------------+
|                                                                                    |
|                      [PASTE REPORTS SCREENSHOT HERE]                               |
|                                                                                    |
+------------------------------------------------------------------------------------+
Figure 5.8: View-only Student and Course Performance Summary Report
```

---

### 5.3 Early Warning Alert Generation & Verification

During system testing using the pre-seeded dataset, the automated warning algorithms produced the following verified console and database outputs:

```text
Initializing Database Connection...
Loaded users count: 8
 - ADMIN: System Admin (admin@sptews.com)
 - TEACHER: Dr. Sarah Johnson (sarah@sptews.com)
 - TEACHER: Prof. Ahmed Khan (ahmed@sptews.com)
 - STUDENT: Ali Hassan (ali@sptews.com)
 - STUDENT: Fatima Zahra (fatima@sptews.com)
 - STUDENT: Omar Farooq (omar@sptews.com)
 - STUDENT: Ayesha Malik (ayesha@sptews.com)
 - STUDENT: Bilal Ahmad (bilal@sptews.com)

Running Automated Early Warning Scan...
[Teacher Notification] Warning Alert generated for Student ID 4 in Course ID 1 | Level: WARNING | Details: Low attendance: 50.0% in CS-301 (below 75% minimum requirement)
[Student Notification] You have a new WARNING performance alert: Low attendance: 50.0% in CS-301 (below 75% minimum requirement)
[Teacher Notification] Warning Alert generated for Student ID 4 in Course ID 1 | Level: AT_RISK | Details: Low marks: Average score is 33.3% in CS-301 (threshold: 50%)
[Student Notification] You have a new AT_RISK performance alert: Low marks: Average score is 33.3% in CS-301 (threshold: 50%)
[Teacher Notification] Warning Alert generated for Student ID 7 in Course ID 1 | Level: WARNING | Details: Low attendance: 70.0% in CS-301 (below 75% minimum requirement)
[Student Notification] You have a new WARNING performance alert: Low attendance: 70.0% in CS-301 (below 75% minimum requirement)

Total Active Alerts Stored in Database: 3
Course 1 (CS-301) Performance Breakdown:
| Roll Number | Student Name | Attendance % | Average Marks % | Status   |
| CS-2024-001 | Ali Hassan   | 50.0%        | 33.3%           | At Risk  |
| CS-2024-002 | Fatima Zahra | 80.0%        | 88.0%           | Good     |
| CS-2024-003 | Ayesha Malik | 70.0%        | 53.3%           | At Risk  |
```

---

### 5.4 Test Cases & Verification Scenarios

| Test Case ID | Test Objective | Input Data / Preconditions | Expected Behavior | Actual Result | Status |
|---|---|---|---|---|---|
| **TC-AUTH-01** | Verify valid administrator authentication | Email: `admin@sptews.com`<br>Pass: `admin123` | Session initialized, navigate to Dashboard | Successfully switched to Dashboard view | **PASS** |
| **TC-AUTH-02** | Verify invalid password rejection | Email: `admin@sptews.com`<br>Pass: `wrongpass` | Show error dialog, reject login | Dialog displayed: "Invalid email or password" | **PASS** |
| **TC-STUD-01** | Student record creation via `UserFactory` | Name: "Zayd Ali", Roll: "CS-2024-004", Dept: "CS", Sem: 3 | Insert into `users` & `students`, table refreshed | Student added with generated ID and display | **PASS** |
| **TC-WARN-01** | Trigger attendance warning alert | Attendance: 5 attended out of 10 classes ($50\%$) | Rule flags $< 75\%$, creates `WARNING` alert | Alert logged, Observers notified, DB updated | **PASS** |
| **TC-WARN-02** | Trigger low marks academic alert | Grades: Quiz 3/10 ($30\%$), Midterm 15/50 ($30\%$) | Average $< 50\%$, creates `AT_RISK` alert | Alert saved, dashboard displays student as at-risk | **PASS** |
| **TC-OBS-01** | Verify Observer pattern decoupled notification | New alert saved in database | `TeacherAlertObserver` & `StudentAlertObserver` execute | Both notification handlers fired without coupling | **PASS** |
| **TC-REP-01** | Generate course performance summary | Course: CS-301 selected | Dynamic table displays Attendance %, Marks %, Status | Table columns built and populated correctly | **PASS** |

---

## 6. CONCLUSION & LEARNING OUTCOMES

### 6.1 Project Summary
The **Student Performance Tracking & Early Warning System (SPTEWS)** was successfully conceptualized, designed, and constructed in fulfillment of the **CT-263 Object-Oriented Analysis & Design** course requirements. The platform addresses the historical shortcomings of educational performance monitoring by providing automated, early-stage intervention alerts.

By establishing strict architectural boundaries across the presentation, business logic, data persistence, and database layers, the application ensures high cohesion and low coupling. Domain entities maintain clear object relationships—including inheritance, aggregation, and composition—while the integration of the **Singleton, Factory Method, Strategy, Observer, and DAO** design patterns demonstrates how classical software engineering principles solve real-world operational challenges.

### 6.2 Key OOAD Insights & Professional Takeaways
1. **Decoupling Business Rules via the Strategy Pattern:** Encapsulating attendance and grading thresholds within dedicated strategy objects enabled algorithmic rules to change independently of UI controllers.
2. **Event-Driven Architectures via the Observer Pattern:** Utilizing an `AlertManager` subject allowed notification handling (teacher dashboard alerts, student intervention logging) to occur seamlessly without contaminating core calculation services with notification logic.
3. **Robust Data Encapsulation with DAOs:** Relying on parameterized DAOs guaranteed complete protection against SQL injection while hiding JDBC mechanics behind domain-friendly method signatures.
4. **Architectural Discipline:** Avoiding shortcuts (e.g., executing SQL directly within controllers or passing UI components into services) produced a clean, maintainable codebase that can be straightforwardly explained, audited, and extended in future iterations.

---

## 7. REFERENCES
1. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
2. Fowler, M. (2002). *Patterns of Enterprise Application Architecture*. Addison-Wesley Professional.
3. Booch, G., Rumbaugh, J., & Jacobson, I. (2005). *The Unified Modeling Language User Guide* (2nd ed.). Addison-Wesley.
4. Oracle Corporation. (2024). *JavaFX Documentation and Architecture Guidelines*. Oracle Technology Network.
5. SQLite Development Team. (2024). *SQLite Database Engine Documentation & Foreign Key Support*. https://sqlite.org/
