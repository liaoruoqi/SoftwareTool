# SoftwareTool Assignment 1 Report

## Purpose and domain

SoftwareTool is a Kotlin command-line reading-list manager. Users can add books, list and search them, mark them finished, and view status totals. JSON persistence keeps the list between runs.

## Design decisions

`ReadingList` contains domain operations and depends on a `Repository` interface. `JsonRepository` stores serialized records using a temporary file and atomic replacement where supported. A `TreeMap` gives deterministic ID order and efficient keyed lookup; each book stores tags in a sorted `Set` to prevent duplicates.

## Toolchain and evidence

The Gradle Wrapper pins the build distribution; plugin and library versions are pinned in `build.gradle.kts`. The current local verification run passed `clean build`, the three JUnit tests, `koverHtmlReport`, and `ktlintCheck`. The Kover report is generated at `build/reports/kover/html/index.html` and is a build output, not committed evidence.

## Workflow and reflection

Keeping build, tests, coverage, and lint commands reproducible makes failures easier to locate and lets another machine repeat the checks. The repository interface lets domain tests run without file-system state. Work log entries and PR history must be recorded as work happens; the existing history must not be rewritten to simulate a workflow.

## Limitations and next steps

This report describes the current implementation and the local verification evidence. Add actual feature-branch and PR links, the assessed tag, and any demonstration observations before final submission. AI assistance was used; review the work and disclose it according to the module rules.

## Sources

- [Kotlin documentation](https://kotlinlang.org/docs/home.html)
- [Gradle user manual](https://docs.gradle.org/current/userguide/userguide.html)
- [kotlinx.serialization guide](https://github.com/Kotlin/kotlinx.serialization)
- [JUnit 5 user guide](https://junit.org/junit5/docs/current/user-guide/)
- [Kover documentation](https://github.com/Kotlin/kotlinx-kover)
- [ktlint Gradle plugin](https://github.com/JLLeitschuh/ktlint-gradle)
