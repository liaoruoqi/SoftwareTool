# SoftwareTool - Assignment 1 Report

## 1. Purpose

SoftwareTool is a Kotlin command-line reading-list manager. It helps a reader keep a small, searchable catalogue of books and track whether each book is wanted, in progress, or finished. The project demonstrates a layered design, persistent data, input validation, data structures, automated tests, and a Git feature-branch workflow.

## 2. User behavior

The CLI supports:

- Add a book with a title, author, and optional comma-separated tags.
- List every book or filter by `want-to-read`, `reading`, or `finished`.
- Search titles, authors, and tags without regard to letter case.
- Replace a book's tags, mark it as being read, mark it finished, or remove it.
- Show totals for all three reading states.

Invalid or missing arguments produce a clear error and a non-zero process status. Book data is stored in `reading-list.json` in the process working directory. A runnable distribution is produced with the Gradle Wrapper; the README contains Windows and Unix-like run commands.

## 3. Design

`executeCommand` translates CLI arguments into domain operations and returns display text. `ReadingList` owns the domain rules and receives data through the `Repository` interface. `JsonRepository` provides file persistence, so domain and parser tests can use an in-memory repository instead of touching the file system.

The in-memory catalogue uses a `TreeMap<Long, Book>`. IDs can be looked up by key and iteration is deterministic by ID. Tags use a sorted set: duplicate values are removed and output order stays stable. The JSON repository serializes records and writes to a temporary sibling file before replacing the saved file, using an atomic move where the file system supports it.

## 4. Verification

The final local clean run used JDK 21 and passed:

| Check | Result |
| --- | --- |
| Gradle `clean build` | Passed |
| JUnit tests | 9 passed |
| Kover HTML report | Generated; 93.1% line coverage |
| ktlint | Passed with no findings |

The tests cover the domain transitions, duplicate and blank input, search, status filtering, tag normalization, removal, command parsing and error cases, and JSON reload across separate repository instances. The generated coverage report is available at `build/reports/kover/html/index.html`; it is a local build artifact rather than a committed file.

The installed CLI was also rehearsed from a disposable directory. Separate process invocations successfully added and retagged a book, listed and searched it, changed its state, showed status totals, and removed it. The JSON file preserved state between invocations. The exact observed sequence is recorded in `DEMO.md`.

## 5. Project workflow

Work is kept in short-lived feature branches, with each change checked before its pull request. The first feature, `feature/remove-books`, was merged through [PR #1](https://github.com/liaoruoqi/SoftwareTool/pull/1). The remaining features are separated into `feature/status-filter`, `feature/edit-book-tags`, and `feature/start-reading`; they still need to be pushed, merged through PRs, and linked here before final submission. The project log records real work as it happens; no commits were backdated or history reconstructed.

## 6. Reflection and limitations

The repository interface made domain tests fast and isolated, while the real JSON test and CLI rehearsal checked the persistence boundary end to end. Extracting the command parser into `executeCommand` made argument handling directly testable. Stable sorting makes output predictable across runs.

The program is intentionally a local, single-user tool. It does not coordinate simultaneous writers, provide a graphical interface, import external catalogues, or support backups and recovery after a damaged JSON file. Those are reasonable future extensions but are outside this assignment's CLI scope.

## 7. AI assistance

AI assistance was used during implementation and documentation. The submitted code and report should be reviewed by the student, and assistance should be disclosed in the format required by the module.

## References

- [Kotlin documentation](https://kotlinlang.org/docs/home.html)
- [Gradle user manual](https://docs.gradle.org/current/userguide/userguide.html)
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
- [JUnit 5 user guide](https://junit.org/junit5/docs/current/user-guide/)
- [Kover](https://github.com/Kotlin/kotlinx-kover)
- [ktlint Gradle plugin](https://github.com/JLLeitschuh/ktlint-gradle)
