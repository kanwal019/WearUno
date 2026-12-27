# Wrist Roulette handoff

## v0.2.0 signed off · 2026-12-26

[v0.2.0](https://github.com/kanwal019/wrist-roulette/tree/v0.2.0) at `890373f` is the baseline for Spin the Wheel. The owner approved the experience on a Galaxy Watch Ultra. See the [changelog](CHANGELOG.md) for the redesigned wheel, player picker, screen wake behavior, history and haptics.

The game runs offline on one watch. It starts with six players, supports 2–8 and saves the count in SharedPreferences. Each player has equal odds. The wheel slows over 3.6 seconds and shows the winner at twelve o’clock. Keep the selection and slowdown math in `Wheel.kt` independent of Compose rendering.

## Verification and delivery

- **Build and CI.** Seven JVM tests passed across wheel math, celebration timing and history. The debug build passed. The [release workflow](https://github.com/kanwal019/wrist-roulette/actions/runs/51945481724) passed on retry, verified the signing certificate and created a draft with the signed APK and checksum.
- **Emulator.** Checks on small and large round API 33 displays covered readability, pointer alignment and repeated taps. Additional emulator checks covered replay, screen timeout, history retention and reset, and haptic preferences. Vibration logs confirmed the four toggle combinations.
- **Physical watch.** The Galaxy Watch Ultra reported version 0.2.0 (code 2). The installed APK matched the downloaded signed APK by SHA-256. The owner approved gameplay, animation, responsiveness and haptics.
- **Upgrade coverage.** The prior watch installation used the debug key. An in-place upgrade from signed v0.1.0 remains unverified. Keep the signed v0.2.0 installation for the next upgrade test.

See the [README](README.md) for Windows setup and watch installation. The [release guide](docs/RELEASE.md) covers automatic versions, tags and signing approval. Keep using the original signing key so existing players can install updates.

## v0.3.0 plan · Party Challenges

The owner approved the [original mockup](docs/mockups/party-challenges-v1.png) and chose Casual and Party levels. The [revised mockup](docs/mockups/party-challenges-v2.png) shows the proposed level selector above the categories. Implementation is pending. Keep Classic mode available and gameplay fully offline.

1. Define the [shared challenge pack](docs/PARTY_CHALLENGES.md#shared-challenge-pack), write the prompts and validate the pack before bundling it with Gradle. Include the [applicable notices](README.md#licensing) in the APK. Put new proprietary artwork in `branding/` or explicitly reference its terms alongside the asset.
2. Test the pure Kotlin selection logic independently of Compose and wheel math. Integrate the [watch flow](docs/PARTY_CHALLENGES.md#proposed-watch-flow), then check the longest prompts and touch targets on small and large round screens. Continue collecting feedback from v0.2.0 players.
3. Before the next release, update the signed v0.2.0 installation in place and verify that the player count and both haptic preferences survive.
