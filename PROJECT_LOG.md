# Project record

Chosen domain: reading-list manager from the allowed Task 1 examples. Use a JSON repository boundary for testability. Data structures: ID-ordered TreeMap and unique-tag Set.

Record real work sessions, decisions, checks, and next steps here as they occur. Do not backdate entries.

## 2026-12-05

- Added `remove <id>` on `feature/remove-books`; added persistence and unknown-ID coverage. PR #1 was merged into `main`.
- Added optional status filtering on `feature/status-filter`; tests cover all statuses and the unfiltered list.
- Added tag replacement on `feature/edit-book-tags`; tags are trimmed, de-duplicated, sorted, and saved.
- Added the `start <id>` transition on `feature/start-reading`; status totals and persistence are covered.
- Extracted the CLI parser as a testable function and covered all commands and invalid input.
- Added a JUnit temporary-directory test for JSON save/reload, ID continuation, and tag ordering.
- Verification on JDK 21: nine tests, Kover HTML report, and ktlint all passed after the latest implementation changes (93.1% line coverage).
- Rehearsed the installed CLI distribution in a disposable directory and recorded observed outputs in `DEMO.md`; verified persistence across separate invocations.
- Remaining: push branches 2–4, merge their PRs in order, record links, create the assessed tag/release, and export the final report PDF.
