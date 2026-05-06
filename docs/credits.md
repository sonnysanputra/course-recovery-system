# Credits & origin

This project grew out of a 4-person group coursework assignment for
**CT038-3-2-OODJ — Object Oriented Development with Java** at Asia Pacific
University of Technology and Innovation (Sept 2025 – Dec 2025 intake).

## Original team (Group 6)

- Sonny Sanputra
- Hilmi
- Mah Biao Jun
- Seong

We jointly submitted a working GUI-driven Java Swing prototype that
satisfied the assignment rubric. The version in this repository is my
(Sonny's) own implementation, written from scratch after the coursework was
graded, with the following improvements over the team's submission:

- Re-designed the package structure (`model` / `repository` / `service` / `ui`).
- Replaced the monolithic `FileStorageManager` (~870 lines) with per-domain
  repositories on top of a generic `CsvRepository<T, K>` base class.
- Replaced cleartext password storage with PBKDF2-HMAC-SHA256, per-user
  random salt, 120,000 iterations.
- Removed hardcoded SMTP credentials; configuration now lives in a
  gitignored `app.properties` file with a dry-run mode for local development.
- Added input validation, a custom exception hierarchy, and structured
  error handling that respects layer boundaries.
- Added a JUnit 5 test suite covering services, repositories, and utilities.
- Replaced NetBeans absolute-positioning Swing forms with hand-coded UI
  using `BorderLayout` / `GridBagLayout`, so the GUI is readable and editable
  without NetBeans tooling.
- Added a Maven build, `.gitignore`, MIT licence, and a GitHub Actions
  workflow so the project builds cleanly on any machine with JDK 17 + Maven.

Every file under `src/` was authored by me; no source from the original
group submission is included.
