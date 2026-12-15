# Ballet Net — Dance Studio Management Platform

**Ballet Net** is a **Vertical SaaS platform** for digitizing the daily academic and administrative operations of dance schools. It is designed around standardized international curricula (such as the **Royal Academy of Dance – RAD** and the **Imperial Society of Teachers of Dancing – ISTD**) and covers curriculum tracking, studio scheduling with conflict detection, session attendance, and certification exam coordination.

The project includes a pilot instance based on real-world domain data from the **Ballet Arts** dance school in Glyfada, Athens (serving 200+ students daily).

> **Status (2nd deliverable):** This release delivers the complete **Java Web Application** implementing the **MVC Model 2** architecture backed by a relational **MySQL** database via **JDBC**. The refined static UI prototype (`WebContent/home.html` & `WebContent/dashboard_refined/`) has been integrated into dynamic **JSP** views driven by **Java Servlets**, business domain models, and SQL-backed **DAO** persistence. Role-Based Access Control (RBAC), session management (`HttpSession`), and the Post-Redirect-Get (PRG) pattern are implemented across all modules.

---

## 🌐 Pilot Deployment & Credentials

- **Dynamic Application URL (2nd Deliverable):** [https://ism.dmst.aueb.gr/ismgroup1/home](https://ism.dmst.aueb.gr/ismgroup1/home)
- **Refined UI Prototype URL (Static):** [https://ism.dmst.aueb.gr/ismgroup1/BalletNet/WebContent/home.html](https://ism.dmst.aueb.gr/ismgroup1/BalletNet/WebContent/home.html)
- **Initial UI Prototype URL (1st Deliverable MVP):** [https://ism.dmst.aueb.gr/ismgroup1/BalletNet/WebContent/index.html](https://ism.dmst.aueb.gr/ismgroup1/BalletNet/WebContent/index.html)

### Role-Based Access Control (RBAC) Accounts

Authentication is managed via HTTP Sessions (`home.jsp` / `login_form.jsp` & `LoginControllerServlet`) against the MySQL database. For academic inspection and grading, the following seeded accounts are available directly on the login screen:

| Role | Username | Password | Notes / Scope |
|---|---|---|---|
| Secretary | `salexiou` | `1111` | Lead Administrator (`SEC-01`) |
| Secretary | `nkostopoulou` | `1112` | Assistant Administrator (`SEC-02`) |
| Teacher | `ekyriakidou` | `2222` | RAD Certified Instructor — 2 groups (`TEA-01`) |
| Teacher | `ddimitriou` | `2223` | Contemporary / Vaganova Instructor (`TEA-02`) |
| Teacher | `akara` | `2224` | Repertoire & Pointe — Shared Intermediate Group (`TEA-03`) |
| Student | `mgeorgiou` | `3333` | Exam Ready Candidate (`STU-01`) |
| Student | `ipapadopoulou` | `3334` | Advanced Foundation Student (`STU-02`) |
| Student | `esavvidou` | `3350` | Unenrolled Student — Empty-State Testing (`STU-18`) |

---

## 🏛️ Implemented System Architecture

The platform follows a clean 3-tier layered **MVC Model 2** architecture:

1. **Presentation Layer (View):** Dynamic JSP pages (`WebContent/dashboard_refined/*.jsp`) styled with Bootstrap 5.3 and custom CSS, alongside the refined static mockups (`WebContent/dashboard_refined/*.html`) and the preserved 1st-deliverable MVP (`WebContent/index.html` & `WebContent/dashboard/*.html`).
2. **Application / Controller Layer:** 
   - **Java Servlets (`balletnet.controllers`):** Handle routing, request parsing, RBAC session gatekeeping, and the **Post-Redirect-Get (PRG)** pattern to eliminate duplicate form submissions.
   - **Domain Model (`balletnet.models`):** Encapsulated domain classes (`User`, `Secretary`, `Teacher`, `Student`, `CourseGroup`, `ScheduledSession`, `CompletedSession`, `Enrollment`, `SyllabusProgress`, `StudentProgress`, `ExamSession`) enforcing business rules and timestamped history tracking.
3. **Data Access Layer (Model / Persistence):** 
   - Managed via JDBC DAO classes connected to a relational **MySQL** database (`sql/sql_schema.sql`), initialized via database seeding for `CourseGroup` and initial `0%` `SyllabusProgress`.

UML Use Case, Class, Database, and Component Diagrams are available in the [`Diagrams`](Diagrams) directory.

---

## 🎯 System Modules, Endpoints & Use Cases

| Role | Dynamic View (`WebContent/dashboard_refined/`) | Refined Prototype (`dashboard_refined/`) | Use Case & Implemented Logic |
|---|---|---|---|
| Secretary | `manage_schedule.jsp` | `manage_schedule.html` | **Manage Schedule & Session Attendance:** Studio timetable allocations with conflict detection, teacher substitutions, and date-stamped session attendance logging (`CompletedSession`). |
| Secretary | `manage_users_enrollments.jsp` | `manage_users_enrollments.html` | **Manage Users & Enrollments:** Administrative management of user accounts (`Student`, `Teacher`), student group enrollments (`Enrollment`), and teacher group assignments. |
| Secretary | `manage_exam_sessions.jsp` | `manage_exam_sessions.html` | **Manage Exam Sessions:** Official RAD/ISTD exam timetable orchestration and eligible candidate roster consolidation. |
| Teacher | `update_class_progress.jsp` | `update_class_progress.html` | **Update Class Progress:** Group syllabus tracking (`SyllabusProgress`) with internal teacher `dailyLog` and timestamped history modal. |
| Teacher | `update_student_progress.jsp` | `update_student_progress.html` | **Update Personal Student Progress:** Individual technical evaluations (`StudentProgress`) with timestamped history, dynamic attendance rate, and exam eligibility certification (`isExamReady`). |
| Student | `view_student_schedule.jsp` | `view_student_schedule.html` | **View Personal Schedule:** Weekly studio timetable per enrolled course group. |
| Student | `view_student_progress.jsp` | `view_student_progress.html` | **View Syllabus & Progress:** Dynamic syllabus completion indicators, timestamped personal evaluation history, dynamically computed attendance rate (`sessionDate >= enrollmentDate`), and upcoming exam details. |

---

## 🔄 Scope Refactoring & Milestone Progress (Deliverable 2)

- **MySQL & JDBC Persistence:** Replaced initial static/in-memory prototypes with full relational persistence (`MySQL`) and SQL database seeding (`CourseGroup` & initial `0%` `SyllabusProgress`).
- **Administrative Autonomy (`Manage Users & Enrollments` & `CompletedSession`):** Enabled the Secretary role to manage user accounts, course enrollments, and date-stamped session attendance (`sessionDate >= Enrollment.enrollmentDate`), relieving teachers of administrative overhead.
- **Timestamped Audit History:** Implemented append-only (`INSERT` on change) history tracking with `evaluatedAt` / `loggedAt` timestamps, latest-record retrieval rules, and UI history modals for `StudentProgress` and `SyllabusProgress` (keeping `dailyLog` restricted to teachers).
- **Iterative UI Refinement:** Preserved the initial 1st-deliverable MVP (`WebContent/index.html` & `WebContent/dashboard/`) while introducing the refined prototype (`WebContent/home.html` & `WebContent/dashboard_refined/`) prior to final JSP integration (`WebContent/home.jsp`).

---

## 👥 Development Team

Academic project developed for the course **"Development and Information Systems Architectures"** (5th Semester), Department of Management Science and Technology (**DMST**), **Athens University of Economics and Business (AUEB)**.

- **Supervising Professor:** Prof. Katerina Pramatari
