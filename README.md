# Course Recovery System (CRS)

> A Java OOP application that helps educational institutions manage how
> students recover failed or incomplete courses. GUI-driven (Swing), backed by
> CSV + binary flat files, with a layered architecture, password hashing, and
> a full JUnit 5 test suite.

![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![JUnit5](https://img.shields.io/badge/Tests-JUnit%205-25A162?logo=junit5&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## Background

This project grew out of a 4-person group assignment for the *Object Oriented
Development with Java* module (CT038-3-2-OODJ) at Asia Pacific University.
After the coursework was submitted and graded, I rebuilt it from scratch as
a solo learning exercise — the goal was to apply what I'd learned about
clean architecture, testing, security, and build tooling to a domain I
already understood. Every file under `src/` is my own work; the original
team is credited in [`docs/credits.md`](docs/credits.md).

## What it does

| Module | What it does |
|---|---|
| **User Management** | Add / update / deactivate `Admin` and `Officer` accounts. Password hashing (PBKDF2). Login / logout timestamps written to a binary audit log. |
| **Eligibility Check** | Computes credit-hour CGPA, applies the `CGPA ≥ 2.0` and `≤ 3 failed courses` rules to determine progression eligibility. |
| **Enrolment** | Lets eligible students re-register for failed courses, respecting the 3-attempt course retrieval policy. |
| **Course Recovery Plan** | List failed components, manage recommendations, define week-by-week milestones, track progress and grading. |
| **Academic Performance Reporting** | Generate per-semester academic reports and export to PDF (OpenPDF). |
| **Email Notifications** | JavaMail (Jakarta Mail) delivery with a dry-run mode for local dev. |

## Architecture

```
┌───────────────┐
│   Swing UI    │   LoginFrame, AdminDashboardFrame, OfficerDashboardFrame, panels
└──────┬────────┘
       │ depends on
┌──────▼────────┐
│   Service     │   AuthService, EligibilityService, RecoveryPlanService,
│               │   ReportService, EmailService, PdfReportService, …
└──────┬────────┘
       │ depends on
┌──────▼────────┐
│  Repository   │   CsvRepository<T> base + per-domain CSV repos,
│               │   plus BinaryAuditLogRepository for login/logout timestamps
└──────┬────────┘
       │ persists to
┌──────▼────────┐
│ data/*.csv    │   Plain-text CSV with proper quoting/escaping
│ data/log_*.bin│   Binary login/logout audit (long timestamp + byte event)
└───────────────┘
```

**Key design decisions:**

- **Interface-driven services.** Each service depends on a `Repository<T>`
  interface, not the concrete CSV impl — easy to swap to JSON/SQLite/JDBC
  later, and easy to inject test doubles.
- **Plain Swing, no NetBeans `.form` files.** GUI is hand-coded with proper
  `LayoutManager`s. Means you can build / read / version-control the UI in
  any IDE.
- **Passwords are never stored in plaintext.** PBKDF2-HMAC-SHA256 with a
  per-user random salt, 120,000 iterations.
- **Configuration via `app.properties`** (gitignored). No credentials in
  source.

## Object-Oriented principles applied

| Concept | Where you'll see it |
|---|---|
| **Inheritance** | `User` → `Admin` / `Officer`; `CsvRepository<T>` → `UserRepository`, `StudentRepository`, … |
| **Polymorphism** | `User.permissions()` returns role-specific permissions; repositories all expose `Repository<T>` |
| **Encapsulation** | Models are immutable where practical; mutators validate; no public fields |
| **Abstraction** | `Repository<T>`, `EmailSender`, `PasswordHasher` are interfaces |
| **Composition** | Services receive their collaborators via constructor injection (no service locator / no `new` in service code) |
| **Modularity** | Strict package boundaries: `model`, `repository`, `service`, `ui`, `util`, `exception`, `config` |

## Project layout

```
course-recovery-system/
├── pom.xml
├── README.md
├── LICENSE
├── .gitignore
├── .github/workflows/ci.yml
├── docs/
│   ├── credits.md                       Team & origin acknowledgement
│   ├── architecture.md                  UML class diagram (Mermaid)
│   ├── use-cases.md                     Detailed use case descriptions
│   └── screenshots/                     GUI screenshots
├── data/                                Runtime data (gitignored, except seed/)
│   └── seed/                            Sample data for first-run bootstrap
└── src/
    ├── main/
    │   ├── java/com/crs/
    │   │   ├── App.java                 Entry point
    │   │   ├── config/                  AppConfig (loads app.properties)
    │   │   ├── exception/               Domain exceptions
    │   │   ├── model/                   Domain entities + enums
    │   │   ├── repository/              CSV + binary persistence
    │   │   ├── service/                 Business logic
    │   │   ├── ui/                      Swing frames & panels
    │   │   └── util/                    CsvUtil, PasswordHasher, validators
    │   └── resources/
    │       └── app.properties.template  Copy → app.properties
    └── test/java/com/crs/
        ├── model/
        ├── repository/
        ├── service/
        └── util/
```

## Quick start

### Prerequisites

- JDK 17 or newer
- Maven 3.9+

### Build & run

```bash
# Clone
git clone https://github.com/sonnysanputra/course-recovery-system.git
cd course-recovery-system

# Configure (only needed once)
cp src/main/resources/app.properties.template src/main/resources/app.properties
# Edit app.properties with your SMTP credentials, OR leave mail.dry-run=true

# Run tests
mvn test

# Build the executable JAR
mvn -q clean package

# Run the app — pick whichever you prefer
java -jar target/course-recovery-system.jar     # fat JAR (recommended)
mvn exec:java                                   # via Maven (no -D flag needed)
```

**Running from an IDE** — open the project as a Maven project, then either:

- **NetBeans**: right-click the project → *Properties* → *Run* → set *Main Class* to `com.crs.App` → click *Run* (▶).
- **IntelliJ IDEA**: it auto-detects `App.java`'s `main()`. Right-click `App.java` → *Run 'App.main()'*.
- **VS Code**: with the Java extension, open `App.java` and click the *Run* code-lens above `main()`.

If you ever see *"no main class found"* when double-clicking the JAR, you've probably run `mvn package` on the original pom (before the fix). Re-run `mvn clean package` so the shade plugin re-builds the manifest with `Main-Class: com.crs.App`.

On first launch, two seed accounts are created:

| Email | Password | Role |
|---|---|---|
| `admin@crs.local` | `admin123` | Course Administrator |
| `officer@crs.local` | `officer123` | Academic Officer |

Change these on first login.

## Running tests

```bash
mvn test                              # all tests
mvn -Dtest=EligibilityServiceTest test  # single test class
```

## What I'd do next

Things I deliberately left out to keep this focused, but that I'd add if this
were going further:

- Swap CSV for SQLite + JDBC (still satisfies the "text or binary file" rule
  technically, but proper relational integrity).
- BCrypt instead of PBKDF2 (PBKDF2 is in the JDK and avoids an extra
  dependency for this repo).
- A simple Mockito-based test for the Swing controllers.
- Internationalisation (i18n) — the original only spoke English.

## License

MIT — see [LICENSE](LICENSE).
