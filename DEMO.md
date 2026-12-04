# Ten-minute demonstration guide

1. (0:00–1:00) State the use case and show the repository layout and branching policy.
2. (1:00–2:30) Run `gradlew.bat clean build`; explain the pinned Gradle Wrapper and JDK 21 toolchain.
3. (2:30–4:00) Run `gradlew.bat test`; show domain and validation tests.
4. (4:00–5:00) Run `gradlew.bat ktlintCheck` and explain that style findings fail the build.
5. (5:00–6:00) Run `gradlew.bat koverHtmlReport` and open the generated report.
6. (6:00–8:30) Demonstrate `add`, `list`, `search`, `tag`, `start`, `finish`, `remove`, and `stats`; show that JSON data survives a second invocation.
7. (8:30–10:00) Explain TreeMap ordering, tag Set, repository boundary, error handling, and one limitation; take questions.

## Rehearsal evidence

Rehearsed on 2026-12-05 with the Gradle `installDist` distribution in `build/demo-run-final`, a disposable directory. Each command ran as a separate process against the same `reading-list.json` file:

```text
Added #1
Tags updated.
#1 [WANT_TO_READ] Kotlin in Action - Dmitry Jemerov [kotlin, reading, reference]
Started reading.
#1 [READING] Kotlin in Action - Dmitry Jemerov [kotlin, reading, reference]
Finished.
WANT_TO_READ: 0
READING: 0
FINISHED: 1
#1 Kotlin in Action - Dmitry Jemerov
Removed.
Reading list is empty.
```

The sequence verified that add, tag editing, status filtering, start, finish, search, stats, removal, and persistence across invocations work. The written schedule above allocates the walkthrough ten minutes; the rehearsal confirmed the commands and results, not a timed presentation.
