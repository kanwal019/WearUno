# Wrist Roulette

Wear OS · Android API 30+

Wrist Roulette is an offline party game for **2–8 players** sharing one Wear OS watch. Designed for the round Galaxy Watch Ultra display, it picks a player with a spin of the wheel. No phone, account or network connection is needed to play.

See the [Wrist Roulette wiki](https://github.com/kanwal019/wrist-roulette/wiki) for watch installation and troubleshooting. See the [product roadmap](docs/ROADMAP.md) for release plans through v1.0.0.

## How to play

1. Give each player a number starting at 1. The game starts with six players and remembers the last count on the watch.
2. Tap the player count, adjust it with **−** or **+**, then tap **OK**.
3. Tap **Spin**. Every player has an equal chance. The wheel slows to a stop over 3.6 seconds, and the controls stay disabled during the spin.
4. The pointer at twelve o’clock marks the winner. The same number appears in the center. Tap **Again** for another round.
5. Swipe up on the stopped wheel or tap the clock icon in the player picker to see **History**. Read left to right, starting at the top. Tap **Back** to return.

History shows the last 10 completed spins in the current game, newest first. The colors match the wheel. Changing the player count clears the results, even if you later switch back to the previous count.

## Haptic settings

Tap the player count, then the gear. **Spin ticks** controls the vibrations as the wheel turns. **Winner** controls the final vibration when it stops. Both are on by default and respect the watch’s system settings. Changes are saved immediately on the watch. Tap **Back**, then **OK** to return to the wheel.

## Build and run

Open the repository root in Android Studio. Set the Gradle JDK to **17** and install **Android SDK Platform 35** and **Android SDK Build-Tools 36.0.0** through SDK Manager. Use the bundled Gradle wrapper for the checked-out branch.

Run the test and debug build tasks from the repository root.

**Windows PowerShell**

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

**macOS or Linux**

```sh
sh ./gradlew testDebugUnitTest assembleDebug
```

The debug APK, Android’s installable app package, is written to `app/build/outputs/apk/debug/app-debug.apk`. Both variants can run on the same watch. Each has its own player count, haptic preferences and spin history.

| Build | Launcher name | Application ID |
|---|---|---|
| Debug | Wrist Roulette Dev | `dev.wristroulette.debug` |
| Release | Wrist Roulette | `dev.wristroulette` |

To try the game in Android Studio, select a round Wear OS emulator and run the **app** configuration.

## GitHub Actions

[Android CI](.github/workflows/android-ci.yml) runs on branch pushes and pull requests. Open a run under **Actions → Android CI** to download the debug APK and reports for seven days. Debug builds are for testing. Use the original release key for updates distributed to friends.

After the first release (`v0.1.0`), use `fix:` for patches, `feat:` for minor versions and `feat!:` for major versions. Pushes to `main` automatically calculate the version, build the APK and create a public tag for qualifying changes. See the [release guide](docs/RELEASE.md) for signing and draft releases.

## Create a signed APK locally

1. Local builds default to 0.1.0 (code 1). For an update, prefer the automated signed draft. To reproduce a tagged version in Android Studio, set `releaseVersion` and `releaseCode` in your local Gradle user properties to the values from the release run, then remove those overrides after building.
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

## Watch sign-off · v0.2.0

The project owner signed off on the [v0.2.0 changes](CHANGELOG.md) after playing the signed build on a Galaxy Watch Ultra. See the [handoff](HANDOFF.md) for verification results.

## Current work and next release

The [v0.2.x milestone](https://github.com/kanwal019/wrist-roulette/milestone/1) focuses on spin recovery, player settings, accessibility and build reliability.

In v0.3.0, [Party Challenges](docs/PARTY_CHALLENGES.md) will add optional prompts after each spin. Classic mode will keep the current wheel. The watch will ship with a [shared challenge pack](docs/PARTY_CHALLENGES.md#shared-challenge-pack) for offline play.

The [roadmap](docs/ROADMAP.md) targets a standalone Android phone app in v0.6.0, custom packs in v0.7.0 and optional synchronization in v0.8.0. Both apps will work independently without an account.

## Contributing

Everyone is welcome to report bugs and suggest features through issues. Pull requests are limited to invited collaborators. See the [contribution policy](CONTRIBUTING.md) for details.

## Licensing

The [MIT License](LICENSE) covers the project code, including the challenge engine, shared schemas and documentation unless separate terms are identified. Keep the MIT copyright and permission notices with copies or substantial portions of the software.

Separate terms cover [original challenge packs](content/packs/LICENSE) and [brand artwork](branding/LICENSE). The existing examples and mockups published through commit `80a83c6` retain their original permissions. Third-party materials retain their own terms.
