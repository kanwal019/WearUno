# Wrist Roulette

Standalone offline Wear OS party game for the Samsung Galaxy Watch Ultra (round screen), built with Kotlin and Compose for Wear OS. Designed for immediate single-watch pass-and-play with zero phone companion, account, or backend dependencies.

## Workflow & Handoff
- Read `HANDOFF.md` at the start of every session for the current milestone, completed work, and next steps.
- Update `HANDOFF.md` before ending a session or when hitting a usage limit so the next agent can resume cleanly.

## Architecture & Code Rules
- **Decouple math from UI:** Keep all wheel physics, angle/sector math, and game state logic strictly independent of Compose UI rendering so it stays fast and unit-testable.
- **Developer context:** Briefly explain unfamiliar Android/Wear OS concepts (e.g., `LaunchedEffect`, `remember`, `RotaryScrollEvent`, Wear lifecycle) using analogies to **.NET** or **React** where helpful.

## Build & Verification
- **Toolchain:** JDK 17, Android SDK 35, and the bundled Gradle wrapper only.
- **Verify changes:** Run `gradlew.bat testDebugUnitTest assembleDebug` (Windows) or `./gradlew testDebugUnitTest assembleDebug` (Unix) before wrapping up.
- **Reporting:** Clearly distinguish between local Gradle build/unit test results, Wear OS emulator behavior, and physical Galaxy Watch Ultra observations.
