# Contributing to Wrist Roulette

Anyone can [open an issue](https://github.com/kanwal019/wrist-roulette/issues/new) to report a bug or suggest a feature. Please check for an existing issue first. For bugs, include the watch model, app version, steps to reproduce, expected result and what happened.

Code contributions are by invitation. Only the repository owner and invited collaborators can open pull requests.

## For collaborators

1. Check existing issues and agree on the scope before starting work.
2. Create a branch from `main`. Keep gameplay offline and wheel selection independent of rendering.
3. Use JDK 17 and the bundled Gradle wrapper. Run `./gradlew testDebugUnitTest assembleDebug lintDebug` or `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug` on Windows.
4. Open a pull request against `main`. Link the issue and describe what changed. Report build results, emulator checks and physical watch tests separately.
5. Resolve review conversations and wait for Android checks to pass before merging.

## Public use

This contribution policy governs participation in this repository. The [licensing terms](README.md#licensing) continue to govern use of the code, challenge packs and artwork.
