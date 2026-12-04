# SoftwareTool — Reading List Manager

A Kotlin command-line reading list with JSON persistence. JDK 21 required.

## Build and check

```shell
./gradlew clean build
./gradlew koverHtmlReport
./gradlew ktlintCheck
```

On Windows use `gradlew.bat`. Coverage report: `build/reports/kover/html/index.html`.
The latest clean run completed successfully: `build`, `test`, `koverHtmlReport`, and `ktlintCheck` passed (8 tests). Kover line coverage: 83.3%.

## Commands

`add <title> <author> [tag1,tag2]`, `list [want-to-read|reading|finished]`, `search <query>`, `tag <id> <tag1,tag2>`, `start <id>`, `finish <id>`, `remove <id>`, `stats`, `help`.

The CLI validates arguments and reports invalid input with a nonzero exit code. Data is stored in `reading-list.json` in the current directory.

## Design

The CLI delegates to a domain service and a repository interface. A `TreeMap` provides stable ID ordering and a `Set` keeps tags unique. JSON persistence writes to a temporary file before replacement.

## Branching and academic integrity

Keep `main` stable. Work on short-lived `feature/*` branches and merge through pull requests after checks pass. Record decisions and progress in `PROJECT_LOG.md` as work happens; never reconstruct a fake history. AI assistance was used; review the code and disclose assistance according to course rules.

## Sources

The project uses Kotlin, kotlinx.serialization, Gradle, JUnit 5, Kover, and ktlint. Consult their official documentation when changing tool configuration.
