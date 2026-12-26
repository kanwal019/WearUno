# Wrist Roulette handoff

## Phase 1 complete

[v0.1.0](https://github.com/kanwal019/WearUno/tree/v0.1.0) is the baseline for Spin the Wheel. The owner liked the first version and shared it privately with a couple of friends. Feedback from those players is pending.

The game runs offline on one watch. It starts with six players, supports 2–8 and saves the count in SharedPreferences. Each player has equal odds. The wheel slows over 3.6 seconds and shows the winner at twelve o’clock. Keep the selection and slowdown math in `Wheel.kt` independent of Compose rendering.

## Verification and delivery

- **Build and CI.** The three JVM wheel tests passed. The [v0.1.0 workflow](https://github.com/kanwal019/WearUno/actions/runs/51866887111) built and signed the APK, verified its certificate and created a draft with a SHA-256 checksum.
- **Physical watch.** The owner confirmed validation on a Galaxy Watch Ultra. Individual observations about haptic timing and touch targets were not recorded.
- **Emulator.** No completed round-screen test is documented. When changing the UI, check small and large round displays for clipping, label readability, repeated taps and alignment between the pointer and winner.

See the [README](README.md) for Windows setup and watch installation. The [release guide](docs/RELEASE.md) covers automatic versions, tags and signing approval. Keep using the original signing key so existing players can install updates.

## Next milestone

Collect feedback before choosing the scope of v0.2.0. For each issue, record the watch model, player count, steps and observed result. Keep the current gameplay as the baseline. A custom icon, visual polish and additional party games remain ideas for consideration.
