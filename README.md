# SoftwareTool — Reading List Manager

A Kotlin command-line reading list with JSON persistence. JDK 21 required.

## Build and check

```shell
./gradlew clean build
./gradlew koverHtmlReport
./gradlew ktlintCheck
```

On Windows use `gradlew.bat`. Coverage report: `build/reports/kover/html/index.html`.

## Commands

`add <title> <author> [tag1,tag2]`, `list`, `search <query>`, `finish <id>`, `stats`, `help`.

The CLI validates arguments and reports invalid input with a nonzero exit code. Data is stored in `reading-list.json` in the current directory.

## Design

The CLI delegates to a domain service and a repository interface. A `TreeMap` provides stable ID ordering and a `Set` keeps tags unique. JSON persistence writes to a temporary file before replacement.

## Branching and academic integrity

Keep `main` stable. Work on short-lived `feature/*` branches and merge through pull requests after checks pass. Record decisions and progress in `PROJECT_LOG.md` as work happens; never reconstruct a fake history. AI assistance was used; review the code and disclose assistance according to course rules.
