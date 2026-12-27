# Wrist Roulette roadmap

Wrist Roulette starts with one question at a gathering. Who goes next? Today, 2–8 people can share one Wear OS watch to pick a player. By v1.0.0, a group should be able to play on either an Android phone or a watch, even if the other device is at home.

This document defines release scope. [GitHub milestones](https://github.com/kanwal019/wrist-roulette/milestones) track active work, and the [changelog](../CHANGELOG.md) records shipped changes. Versions below show the planned sequence. Dates remain open.

## Current release · v0.2.x

The core wheel shipped in v0.1.0. The owner signed off on the v0.2.0 experience on Galaxy Watch Ultra. The [Stability and Quality milestone](https://github.com/kanwal019/wrist-roulette/milestone/1) comes next.

1. Start with [#13](https://github.com/kanwal019/wrist-roulette/issues/13). Preserve an interrupted spin when Android recreates the screen.
2. Make player changes take effect only on confirmation. Keep the winner and history until a different count is confirmed. Check text scaling on round screens.
3. Resolve the remaining versioning, lint and Gradle issues. Collect feedback from existing players.

Before signing off, resolve high-priority defects and run a physical watch regression test. Install the signed candidate over signed v0.2.0 without uninstalling. Verify the player count, Spin ticks and Winner preferences survive. Record build, emulator and physical device results separately in the [handoff](../HANDOFF.md).

## Planned releases

| Release | What players get | How to verify it |
| --- | --- | --- |
| [v0.3.0 · Party Challenges](PARTY_CHALLENGES.md) | Classic play plus optional Casual and Party challenges. Seven categories, Surprise Me and 140 prompts. | Start offline, spin, skip a prompt for the same player and finish a round. Verify level filtering, prompt history and readability on small and large watches. |
| [v0.4.0 · Gameplay Enhancements](https://github.com/kanwal019/wrist-roulette/milestone/3) | Optional elimination and no-repeat modes, round counts, session statistics and restart controls. | Play complete games with two and eight people. Confirm the final winner, clear state on restart and preserve independent spins in Classic. |
| v0.5.0 · Personalization | Wheel themes, player initials, spin timing, vibration and celebration preferences. | Restart the watch app and check saved choices, readable contrast and touch targets on round displays. |
| v0.6.0 · Android Mobile App | Standalone phone gameplay, player groups and challenge browsing. | Play a full session on a phone in airplane mode without a paired watch. Run the same game-rule tests for both apps. |
| v0.7.0 · Custom Challenge Packs | Create, edit, validate, import and export packs on the phone. Play compatible packs on either device. | Round-trip a valid pack, reject malformed content and retain the last working pack. Test the bundled fallback on each device. |
| v0.8.0 · Cross-device Experience | Optional transfer of packs and preferences between phone and watch. | Interrupt and retry a transfer. Check that neither device loses local content and both still play independently. |
| v0.9.0 · Public Beta | Google Play testing, broader device coverage, localization and accessibility improvements. | Review feedback, battery use, stability, privacy disclosures and store listings on both platforms. |
| v1.0.0 · Production Launch | Public Google Play releases for Wear OS and Android with onboarding and support. | Verify signed upgrades, offline play, release automation, content notices and player documentation for both apps. |

## Engineering decisions

- Build both interfaces with Kotlin and Jetpack Compose. Use Wear OS components for the round watch. Keep game rules and wheel math in plain Kotlin so both apps can exercise them without rendering a screen.
- Share a [versioned JSON pack](PARTY_CHALLENGES.md#shared-challenge-pack). Bundle validated content for first launch. Keep challenge history separate from player selection.
- Keep setup optional. Core play requires no pairing, account, subscription or internet access. Every challenge can be skipped. Keep complex content editing on the phone.
- Measure watch APK size and battery impact before adding dependencies. Revisit AWS delivery or a .NET service only if a concrete feature needs it. Neither is a launch dependency.

## Planning and releases

Use milestones for release outcomes. Keep ideas and future implementation details in private planning until work begins. Track defects and active development separately. Treat signed upgrades, device checks and distribution as [release checklist](RELEASE.md) work.

Update this roadmap when scope changes. At each release, record what shipped, update player instructions and move the active milestone forward.
