# Architecture

## Layered design

```
┌─────────────────────────────────────────────────────────────┐
│                          UI (Swing)                         │
│   LoginFrame, AdminDashboardFrame, OfficerDashboardFrame    │
│   + role-specific panels (Users, Eligibility, Recovery, …)  │
└────────────────────────┬────────────────────────────────────┘
                         │ depends on services only
┌────────────────────────▼────────────────────────────────────┐
│                          Service                             │
│ AuthService, UserService, StudentService, CourseService,     │
│ EligibilityService, EnrolmentService, RecoveryPlanService,   │
│ ReportService, PdfReportService, EmailService,               │
│ PasswordResetService                                         │
└────────────────────────┬────────────────────────────────────┘
                         │ depends on repositories only
┌────────────────────────▼────────────────────────────────────┐
│                        Repository                            │
│ Repository<T,K> ← CsvRepository<T,K> ← {                    │
│   UserRepository, StudentRepository, CourseRepository,       │
│   AssessmentComponentRepository, EnrolmentRepository,        │
│   ComponentMarkRepository, RecommendationRepository,         │
│   MilestoneRepository                                        │
│ }                                                            │
│ AuditLogRepository (custom binary format)                    │
└────────────────────────┬────────────────────────────────────┘
                         │ persists to flat files
                         ▼
                 data/*.csv  +  data/audit.bin
```

## Class relationships (key bits)

```mermaid
classDiagram
    class User {
        <<abstract>>
        +String userId
        +String name
        +String email
        +boolean active
        +String passwordHash
        +Role role()*
        +boolean hasPermission(Permission)
    }
    class Admin {
        +Role role()
    }
    class Officer {
        +Role role()
    }
    User <|-- Admin
    User <|-- Officer

    class Repository~T,K~ {
        <<interface>>
        +save(T)
        +saveAll(List~T~)
        +findById(K) Optional~T~
        +findAll() List~T~
        +deleteById(K) boolean
    }
    class CsvRepository~T,K~ {
        <<abstract>>
        #encode(T) List~String~
        #decode(List~String~) T
        #keyOf(T) K
    }
    Repository <|.. CsvRepository
    CsvRepository <|-- UserRepository
    CsvRepository <|-- StudentRepository
    CsvRepository <|-- CourseRepository
    CsvRepository <|-- EnrolmentRepository
    CsvRepository <|-- ComponentMarkRepository
    CsvRepository <|-- RecommendationRepository
    CsvRepository <|-- MilestoneRepository

    class Enrolment {
        +int attemptNumber
        +EnrolmentStatus status
        +Optional~Grade~ finalGrade
        +complete(Grade)
        +withdraw()
    }
    Enrolment --> Grade
    Enrolment --> EnrolmentStatus
```

## OOP principles applied

| Principle | Where it shows up |
|-----------|-------------------|
| **Inheritance** | `User` → `Admin` / `Officer`; `CsvRepository<T>` → all per-domain repos. |
| **Polymorphism** | `User.role()` is abstract; the `Repository<T,K>` interface lets services swap implementations. |
| **Encapsulation** | All entity fields are private with controlled mutators; `User.passwordHash` is never the cleartext. |
| **Abstraction** | `Repository<T,K>`, `EmailSender`-style services, `PasswordHasher` — implementations live behind interfaces / abstract classes. |
| **Composition** | Services receive their collaborators via constructor injection (no static singletons, no service locator). |
| **Modularity** | Strict package boundaries: a UI class never imports a repository directly. |

## Data files

| File | What's in it |
|------|--------------|
| `data/users.csv` | All admins and officers, with hashed passwords. |
| `data/students.csv` | Student records. |
| `data/courses.csv` | Course catalogue. |
| `data/components.csv` | Per-course assessment components. |
| `data/enrolments.csv` | Per-attempt enrolment records. |
| `data/component_marks.csv` | Per-component marks for each student. |
| `data/recommendations.csv` | Recovery-plan recommendations. |
| `data/milestones.csv` | Recovery-plan milestones. |
| `data/audit.bin` | Binary login/logout audit log (assignment requirement). |
| `data/email_outbox.log` | Dry-run email log (when `mail.dry-run=true`). |

## Use case overview

```mermaid
flowchart LR
    Admin([Course Administrator])
    Officer([Academic Officer])

    Admin --> UM[User Management]
    Admin --> CM[Course Catalogue]
    Admin --> MM[Component Marks]
    Admin --> AL[Audit Log]

    Officer --> EC[Eligibility Check]
    Officer --> EN[Enrolment]
    Officer --> RP[Recovery Plan]
    Officer --> RR[Reports]

    UM --> Email[Email Notifications]
    EN --> Policy{{Course Retrieval Policy}}
    EC --> CGPA{{CGPA + ≤3 fails}}
    RR --> PDF[PDF Export]
```
