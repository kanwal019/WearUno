# Contributing to Wrist Roulette

Development is by invitation. The repository owner and invited collaborators manage issues and pull requests. We do not accept unsolicited issues or pull requests from outside contributors.

## For collaborators

1. Check existing issues and agree on the scope before starting work.
2. Create a branch from `main`. Keep gameplay offline and wheel selection independent of rendering.
3. Use JDK 17 and the bundled Gradle wrapper. Run `./gradlew testDebugUnitTest assembleDebug lintDebug` or `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug` on Windows.
4. Open a pull request against `main`. Link the issue and describe what changed. Report build results, emulator checks and physical watch tests separately.
5. Resolve review conversations and wait for Android checks to pass before merging.

## Public use

This contribution policy governs participation in this repository. The [licensing terms](README.md#licensing) continue to govern use of the code, challenge packs and artwork.
