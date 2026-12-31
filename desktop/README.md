# MaceCraft Desktop (Windows)

The same MaceCraft trainer as the Android app, as a Windows `.exe` built with Kotlin and Java Swing.

- Compiles the exact same content files from `../app/src/main/java/com/ace/maceacademy` (`Models.kt`, `Lessons.kt`, `QuizData.kt`, `CombosScenarios.kt`, `ExtraData.kt`, `MaceMath.kt`), so the lessons, quizzes, combos, scenarios, glossary and the smash math are identical to the phone app.
- Screens: Home, Learn (20 lessons with blocks and check questions), Drills (Smash Lab calculator, Timing Drill with SPACE strike, Counter Trainer), Quiz (10 questions, categories), Combos (mark learned), Scenarios, Glossary (filterable), Progress (XP, ranks, reset).
- Progress is saved to `%USERPROFILE%\.macecraft\progress.properties`.
- No network, no accounts.

Build (GitHub Actions, windows-latest): `gradle -p desktop fatJar`, then `jpackage --type app-image` wraps the jar with a bundled Java runtime. The release gets `MaceCraft-Windows.zip`: unzip the folder and run `MaceCraft.exe` inside it.

Local build: `gradle -p desktop fatJar` from the repo root, then `java -jar desktop/build/libs/macecraft-desktop.jar`. Pally here.
