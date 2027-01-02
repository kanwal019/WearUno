# Wrist Roulette

Wear OS and Android phones · API 30+

Wrist Roulette is an offline party game for **2–8 players** sharing one watch or phone. Each app runs independently without an account, network connection or paired device.

[Install or update on a Wear OS watch](docs/WEAR_OS.md) · [Build from source](#build-and-run) · [Release workflow](docs/RELEASE.md)

The bundled Party pack has 140 challenges across seven categories and two levels. Both apps offer independent spins, elimination and no-repeat turns.

## Play on an Android phone

Choose the player count, **Classic** or **Party**, and a game rule. In Party mode, choose a level and category or **Surprise Me**. Tap **Start game**, then **Spin**. In Party mode, **Skip** replaces the prompt for the same player and **Done** returns to the wheel.

Open **Statistics** for the spin count, round progress, individual selections and recent results. **Restart** clears the current game. **Setup** lets you change the rules for a new game.

## Play on Wear OS

Choose **Classic** for the wheel alone. For a challenge after each spin, choose **Party**, pick a level, then select a category or **Surprise Me**. Each new session starts on Casual.

1. Give each player a number starting at 1. The game starts with six players and remembers the last count on the watch.
2. Tap the player count, adjust it with **−** or **+**, then tap **OK**.
3. Tap **Spin**. Every player has an equal chance. The wheel slows to a stop over 3.6 seconds by default, and the controls stay disabled during the spin.
4. The pointer at twelve o’clock marks the winner. In Party mode, the winner’s challenge appears after the celebration. **Skip** gives the same player another prompt. **Done** returns to the wheel with the same settings. Tap **Again** for another round.
5. Swipe up on the stopped wheel or tap the clock icon in the player picker to see **History**. Read left to right, starting at the top. Tap **Back** to return.

History shows the last 10 completed spins in the current game, newest first. The colors match the wheel. Changing the player count clears the results, even if you later switch back to the previous count.

## Wheel themes and initials

Tap the player count, then the gear and **Customize**. Choose **Original**, **Ocean** or **Sunset**. Scroll to a player, enter up to two letters and tap **OK**. Tap **Clear** to use the player number again. Players with matching initials use their numbers until the initials are unique.

The watch saves the theme and initials by player number. The wheel, winner, challenges, history and statistics use the current labels.

## Game rules and statistics

Tap the player count on the wheel, then the gear and **Game rules**. These options work with Classic and Party.

- **Classic spins** give every player an equal chance on every spin.
- **Elimination** removes the selected player from the next spin. The last player left wins.
- **No repeats** gives everyone a turn before the full group becomes eligible again.

Scroll to **Statistics** for the total spins, round progress and each player’s selection count. Skipping a challenge keeps the same turn. Changing the rule, confirming a different player count or tapping **Restart** starts a new game and clears the counts and history.

## Spin and feedback

Tap the player count, then the gear and **Spin & feedback**. Choose **2 s**, **3.6 s** or **6 s** for the next spin. Turn off **Celebrate** to skip the winner animation and see Party challenges as soon as the wheel stops.

**Spin ticks** controls the vibrations as the wheel turns. **Winner** controls the final vibration when it stops. Both respect the watch’s system settings. Celebration and both vibrations are on by default. Changes are saved immediately on the watch. Swipe right to return to Settings, then swipe right again and tap **OK**.

## Build and run

Open the repository root in Android Studio. Set the Gradle JDK to **17** and install **Android SDK Platform 35** and **Android SDK Build-Tools 36.0.0** through SDK Manager. Use the bundled Gradle wrapper for the checked-out branch.

Run the challenge pack validator, shared game tests, watch unit tests and both debug builds from the repository root.

**Windows PowerShell**

```powershell
.\gradlew.bat :buildSrc:test :game:test testDebugUnitTest assembleDebug
```

**macOS or Linux**

```sh
sh ./gradlew :buildSrc:test :game:test testDebugUnitTest assembleDebug
```

In Android Studio, select **phone** for an Android phone or phone emulator and **app** for Wear OS. The phone debug APK is at `phone/build/outputs/apk/debug/phone-debug.apk` and uses `dev.wristroulette.phone.debug`. To test standalone play, enable airplane mode before first launch and rotate the phone during a spin and a challenge.

The watch debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. Both watch variants can run on the same watch. Each has its own saved player count, themes, initials and feedback preferences.

| Build | Launcher name | Application ID |
|---|---|---|
| Debug | Wrist Roulette Dev | `dev.wristroulette.debug` |
| Release | Wrist Roulette | `dev.wristroulette` |

For Android Studio, wireless ADB, signed APK updates and troubleshooting, see the [Wear OS deployment guide](docs/WEAR_OS.md).

### Challenge pack validation

The [v1 JSON schema](content/schemas/challenge-pack-v1.schema.json) defines the pack metadata, categories and prompts. Keep category and prompt IDs stable when editing text. Each prompt references a category by `categoryId` and uses the `casual` or `party` level.

Gradle validates the [English pack](content/packs/party-essentials.en.json) before packaging either build. It requires seven categories with ten prompts per level in each category (140 total). A missing pack, duplicate IDs, unknown categories, blank prompts or invalid counts stop the build.

The APK includes the validated pack at `assets/packs/party-essentials.en.json` and its [license](content/packs/LICENSE) at `assets/packs/LICENSE`. The validator tests use temporary fixtures. The shared Kotlin selector tests read the same pack from the test resources.

### Verify Party Challenges before release

Use a fresh debug install on a round Wear OS emulator. Enable airplane mode and turn off Wi-Fi before opening the app for the first time.

1. Spin in **Classic** and confirm the pointer and winner agree. Return to the mode picker and choose **Party**.
2. Select **Casual** and **Surprise Me**. After the celebration, check that the prompt matches the displayed category and level in the English pack. Tap **Skip** and confirm the prompt changes for the same player. Tap **Done** and check that History shows one result per spin.
3. Switch to the **Party** level and choose **Cheers**. Spin again, then use **Skip** to cycle through all ten prompts. Check that **Done** preserves the level and category for the next spin. Change categories and verify the next prompt matches.
4. Repeat on 384 × 384 and 454 × 454 round emulators at default and enlarged text sizes. Check that the longest prompts are readable and both controls are reachable.
5. Compare the APK size in bytes with the previous build of the same variant. Record both versions and sizes.
6. On a Galaxy Watch Ultra, check touch targets, spin ticks and winner vibration. Leave an active challenge for Home and return through Recents. Check that the player and prompt are preserved. Record physical watch results separately from emulator results.

## GitHub Actions

[Android CI](.github/workflows/android-ci.yml) runs on branch pushes and pull requests. Open a run under **Actions → Android CI** to download the debug APK and reports for seven days. Debug builds are for testing. Use the original release key for updates distributed to friends.

After the first release (`v0.1.0`), use `fix:` for patches, `feat:` for minor versions and `feat!:` for major versions. Pushes to `main` automatically calculate the version, build the APK and create a public tag for qualifying changes. See the [release guide](docs/RELEASE.md) for signing and draft releases.

## Install or update on a Galaxy Watch

Follow the [Wear OS deployment guide](docs/WEAR_OS.md) to run a debug build or install a signed APK. For signing and distribution, see the [release guide](docs/RELEASE.md).

## How it works

The [game module](game/build.gradle) is a Kotlin/JVM library shared by the watch and Android phone apps. It has no Android or Compose dependencies. Run `./gradlew :game:test` to test the rules independently. Each app loads its bundled asset and passes its stream to the shared reader.

- [MainActivity.kt](app/src/main/java/dev/wristroulette/MainActivity.kt) draws the wheel with Compose for Wear OS, handles taps and requests haptic ticks during the spin followed by a confirmation pulse. It stores preferences locally in SharedPreferences.
- [Wheel.kt](game/src/main/kotlin/dev/wristroulette/Wheel.kt) contains the pure Kotlin math. It picks a player uniformly, chooses a landing point away from the wedge boundaries and calculates the slowdown independently of rendering.
- [SpinState.kt](game/src/main/kotlin/dev/wristroulette/SpinState.kt) tracks eligible players, the current draw, spin duration and game statistics. [ChallengeSelector.kt](game/src/main/kotlin/dev/wristroulette/ChallengeSelector.kt) tracks prompts separately so skipping preserves the current turn.

## Contributing

Everyone is welcome to report bugs and suggest features through issues. Pull requests are limited to invited collaborators. See the [contribution policy](CONTRIBUTING.md) for details.

## Licensing

The [MIT License](LICENSE) covers the project code, including the challenge engine, shared schemas and documentation unless separate terms are identified. Keep the MIT copyright and permission notices with copies or substantial portions of the software.

Separate terms cover [original challenge packs](content/packs/LICENSE) and [brand artwork](branding/LICENSE). The existing examples and mockups published through commit `80a83c6` retain their original permissions. Third-party materials retain their own terms.
