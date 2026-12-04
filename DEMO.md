# Ten-minute demonstration plan

1. (0:00–1:00) State the use case and show the repository layout and branching policy.
2. (1:00–2:30) Run `gradlew.bat clean build`; explain the pinned Gradle Wrapper and JDK 21 toolchain.
3. (2:30–4:00) Run `gradlew.bat test`; show domain and validation tests.
4. (4:00–5:00) Run `gradlew.bat ktlintCheck` and explain that style findings fail the build.
5. (5:00–6:00) Run `gradlew.bat koverHtmlReport` and open the generated report.
6. (6:00–8:30) Demonstrate `add`, `list`, `search`, `finish`, and `stats`; show that JSON data survives a second invocation.
7. (8:30–10:00) Explain TreeMap ordering, tag Set, repository boundary, error handling, and one limitation; take questions.

Use a disposable working directory for the live demo so it does not modify personal reading-list data. Replace this plan with the commands and results actually demonstrated during rehearsal.
