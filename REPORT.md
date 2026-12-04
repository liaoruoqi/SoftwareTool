# SoftwareTool Assignment 1 Report

## Purpose and domain

SoftwareTool is a Kotlin command-line reading-list manager. Users can add books, list by status, search, edit tags, start or finish reading, remove books, and view status totals. JSON persistence keeps the list between runs.

## Design decisions

`ReadingList` contains domain operations and depends on a `Repository` interface. `JsonRepository` stores serialized records using a temporary file and atomic replacement where supported. A `TreeMap` gives deterministic ID order and efficient keyed lookup; each book stores tags in a sorted `Set` to prevent duplicates.

## Toolchain and evidence

The Gradle Wrapper pins the build distribution; plugin and library versions are pinned in `build.gradle.kts`. The latest clean local run passed `build`, eight JUnit tests, `koverHtmlReport`, and `ktlintCheck`; Kover reports 83.3% line coverage. The Kover report is generated at `build/reports/kover/html/index.html` and is a build output, not committed evidence.

## Workflow and reflection

Keeping build, tests, coverage, and lint commands reproducible makes failures easier to locate and lets another machine repeat the checks. The repository interface lets domain tests run without file-system state. Changes are being developed on real short-lived feature branches and merged through PRs; the project log records work as it happens and does not reconstruct earlier history.

## Limitations and next steps

This report describes the implementation and local verification evidence. Add the remaining PR links, assessed tag, and demonstration observations before final submission. AI assistance was used; review the work and disclose it according to the module rules.

## Sources

- [Kotlin documentation](https://kotlinlang.org/docs/home.html)
- [Gradle user manual](https://docs.gradle.org/current/userguide/userguide.html)
- [kotlinx.serialization guide](https://github.com/Kotlin/kotlinx.serialization)
- [JUnit 5 user guide](https://junit.org/junit5/docs/current/user-guide/)
- [Kover documentation](https://github.com/Kotlin/kotlinx-kover)
- [ktlint Gradle plugin](https://github.com/JLLeitschuh/ktlint-gradle)
