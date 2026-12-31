# Wrist Roulette

Wear OS · Android API 30+

Wrist Roulette is an offline party game for **2–8 players** sharing one Wear OS watch. Designed for the round Galaxy Watch Ultra display, it picks a player with a spin of the wheel. No phone, account or network connection is needed to play.

See the [Wrist Roulette wiki](https://github.com/kanwal019/wrist-roulette/wiki) for watch installation and troubleshooting.

## How to play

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

Run the challenge pack validator tests, app unit tests and debug build from the repository root.

**Windows PowerShell**

```powershell
.\gradlew.bat :buildSrc:test testDebugUnitTest assembleDebug
```

**macOS or Linux**

```sh
sh ./gradlew :buildSrc:test testDebugUnitTest assembleDebug
```

The debug APK, Android’s installable app package, is written to `app/build/outputs/apk/debug/app-debug.apk`. Both variants can run on the same watch. Each has its own player count, haptic preferences and spin history.

| Build | Launcher name | Application ID |
|---|---|---|
| Debug | Wrist Roulette Dev | `dev.wristroulette.debug` |
| Release | Wrist Roulette | `dev.wristroulette` |

To try the game in Android Studio, select a round Wear OS emulator and run the **app** configuration.

### Challenge pack validation

The [v1 JSON schema](content/schemas/challenge-pack-v1.schema.json) defines the pack metadata, categories and prompts. Keep category and prompt IDs stable when editing text. Each prompt references a category by `categoryId` and uses the `casual` or `party` level.

Gradle validates the [English pack](content/packs/party-essentials.en.json) before packaging either build. It requires seven categories with ten prompts per level in each category (140 total). A missing pack, duplicate IDs, unknown categories, blank prompts or invalid counts stop the build.

The APK includes the validated pack at `assets/packs/party-essentials.en.json` and its [license](content/packs/LICENSE) at `assets/packs/LICENSE`. The validator tests use temporary fixtures. The Kotlin selector tests use the bundled pack.

### Verify Party Challenges before release

Use a fresh debug install on a round Wear OS emulator. Enable airplane mode and turn off Wi-Fi before opening the app for the first time.

1. Spin in **Classic** and confirm the pointer and winner agree. Return to the mode picker and choose **Party**.
2. Select **Casual** and **Surprise Me**. After the celebration, check that the prompt matches the displayed category and level in the English pack. Tap **Skip** and confirm the prompt changes for the same player. Tap **Done** and check that History shows one result per spin.
3. Switch to the **Party** level and choose **Cheers**. Spin again, then use **Skip** to cycle through all ten prompts. Check that **Done** preserves the level and category for the next spin. Change categories and verify the next prompt matches.
4. Repeat on 384 × 384 and 454 × 454 round emulators at default and enlarged text sizes. Check that the longest prompts are readable and both controls are reachable.
5. Compare the APK size in bytes with the previous build of the same variant. Record both versions and sizes.
6. On a Galaxy Watch Ultra, check touch targets, spin ticks and winner vibration. Leave an active challenge for Home and return through Recents. Check that the player and prompt are preserved. Record physical watch results separately from emulator results in [#36](https://github.com/kanwal019/wrist-roulette/issues/36).

## GitHub Actions

[Android CI](.github/workflows/android-ci.yml) runs on branch pushes and pull requests. Open a run under **Actions → Android CI** to download the debug APK and reports for seven days. Debug builds are for testing. Use the original release key for updates distributed to friends.

After the first release (`v0.1.0`), use `fix:` for patches, `feat:` for minor versions and `feat!:` for major versions. Pushes to `main` automatically calculate the version, build the APK and create a public tag for qualifying changes. See the [release guide](docs/RELEASE.md) for signing and draft releases.

## Create a signed APK locally

1. Local builds use the highest stable version tag reachable from HEAD and count those tags for the version code. For example, five releases through `v0.2.3` give `0.2.3-dev-debug` (code 5) for debug and `0.2.3-dev` for release. Archives and checkouts without reachable tags use `0.0.0-dev` (code 1) with the same debug suffix. For an update, prefer the automated signed draft. To reproduce a tagged release in Android Studio, set `releaseVersion` and `releaseCode` in your local Gradle user properties to the values from the release run, then remove those overrides after building.
2. In Android Studio, choose **Build → Generate Signed App Bundle or APK → APK** and select the **app** module.
3. Select the existing release keystore and key alias. Create a key only for the first release. Back up the keystore and credentials securely outside the repository. Updates require the same signing key.
4. Choose **release** and finish the build. With the default output location, share only `app/release/app-release.apk`. Git ignores the generated output.

## Install or update on a Galaxy Watch

Use a trusted Wi-Fi network shared by the watch and PC. On the watch, open **Settings → About watch → Software information** and tap **Software version** five times to enable developer mode. Under **Developer options**, enable **ADB debugging** and **Wireless debugging**, then select **Pair new device**.

Android Debug Bridge (ADB) installs the APK directly on the watch. Run these commands in PowerShell from the repository root. They use the default Windows SDK location and work even when `adb` is missing from `PATH`.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb version
$pair = Read-Host 'Enter IP:port from Pair new device'
& $adb pair $pair
```

Enter the pairing code when prompted. Return to the main **Wireless debugging** screen and use the **IP address and port** shown there. The connection port can differ from the pairing port.

```powershell
$watch = Read-Host 'Enter IP:port from Wireless debugging'
& $adb connect $watch
& $adb devices
```

Once the watch appears as `device`, run either or both install commands. The release example assumes you saved the v0.2.0 APK in Downloads. The `-s` option targets that watch even when an emulator is running.

```powershell
# Signed release
$apk = "$env:USERPROFILE\Downloads\WristRoulette-v0.2.0.apk"
& $adb -s $watch install -r $apk

# Local debug build (Wrist Roulette Dev)
& $adb -s $watch install -r .\app\build\outputs\apk\debug\app-debug.apk

& $adb -s $watch shell pm list packages dev.wristroulette
& $adb disconnect $watch
```

After `Success`, turn off wireless debugging and ADB debugging, then open the desired variant from the watch’s app drawer. For updates, use the same application ID and signing key with `install -r` to retain that variant’s data.

### One-time migration from an old debug build

Older debug builds used the release ID. You can install **Wrist Roulette Dev** immediately. Its settings start fresh. If a signed release fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, check the old installation while connected.

```powershell
& $adb -s $watch shell dumpsys package dev.wristroulette | Select-String 'Package \[|flags=|versionName='
```

Only if the **exact** `dev.wristroulette` package shows `DEBUGGABLE` and you know it is an old debug build, uninstall that old copy from the watch and retry the signed release. Uninstalling erases that copy’s data. **Keep an existing signed release installed.** If its key differs, obtain an update signed with the original key.

## How it works

- [MainActivity.kt](app/src/main/java/dev/wristroulette/MainActivity.kt) draws the wheel with Compose for Wear OS, handles taps and requests haptic ticks during the spin followed by a confirmation pulse. It saves the player count in SharedPreferences, Android’s local key-value store.
- [Wheel.kt](app/src/main/java/dev/wristroulette/Wheel.kt) contains the pure Kotlin math. It picks a player uniformly, chooses a landing point away from the wedge boundaries and calculates the slowdown independently of rendering.

## Latest milestone · v0.2.0

The project owner signed off on the [v0.2.0 changes](CHANGELOG.md) after playing the signed build on a Galaxy Watch Ultra. See the [handoff](HANDOFF.md) for verification results.

## Contributing

Everyone is welcome to report bugs and suggest features through issues. Pull requests are limited to invited collaborators. See the [contribution policy](CONTRIBUTING.md) for details.

## Licensing

The [MIT License](LICENSE) covers the project code, including the challenge engine, shared schemas and documentation unless separate terms are identified. Keep the MIT copyright and permission notices with copies or substantial portions of the software.

Separate terms cover [original challenge packs](content/packs/LICENSE) and [brand artwork](branding/LICENSE). The existing examples and mockups published through commit `80a83c6` retain their original permissions. Third-party materials retain their own terms.
