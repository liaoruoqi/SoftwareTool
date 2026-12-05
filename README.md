# SoftwareTool — Reading List Manager

A Kotlin command-line reading list with JSON persistence. JDK 21 required.

## Build and check

```shell
./gradlew clean build
./gradlew koverHtmlReport
./gradlew ktlintCheck
```

On Windows use `gradlew.bat`. Coverage report: `build/reports/kover/html/index.html`.
The latest clean run completed successfully: `build`, `test`, `koverHtmlReport`, and `ktlintCheck` passed (9 tests). Kover line coverage: 93.1%.

## Commands

`add <title> <author> [tag1,tag2]`, `list [want-to-read|reading|finished]`, `search <query>`, `tag <id> <tag1,tag2>`, `start <id>`, `finish <id>`, `remove <id>`, `stats`, `help`.

The CLI validates arguments and reports invalid input with a nonzero exit code. Data is stored in `reading-list.json` in the current directory.

## Run the CLI

Build the runnable distribution once, then invoke it from a working directory where you want `reading-list.json` stored:

```shell
gradlew.bat installDist
build\install\SoftwareTool\bin\SoftwareTool.bat add "Kotlin in Action" "Dmitry Jemerov" kotlin,programming
build\install\SoftwareTool\bin\SoftwareTool.bat list reading
```

On Linux or macOS, use `./gradlew installDist` and `build/install/SoftwareTool/bin/SoftwareTool`.

## Design

The CLI parser delegates to a domain service and a repository interface. A `TreeMap` provides stable ID ordering and a sorted `Set` keeps tags unique. JSON persistence writes to a temporary file before replacement.

## Branching and academic integrity

Keep `main` stable. Work on short-lived `feature/*` branches and merge through pull requests after checks pass. Record decisions and progress in `PROJECT_LOG.md` as work happens; never reconstruct a fake history. AI assistance was used; review the code and disclose assistance according to course rules.

## Sources

The project uses Kotlin, kotlinx.serialization, Gradle, JUnit 5, Kover, and ktlint. Consult their official documentation when changing tool configuration.
