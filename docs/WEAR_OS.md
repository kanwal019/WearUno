# Deploy Wrist Roulette to Wear OS

Use a Wear OS watch running Android API 30 or later, or a Wear OS emulator. The app runs independently on the watch. A wireless connection is needed for wireless deployment only.

| Build | Launcher name | Package | Source |
| --- | --- | --- | --- |
| Debug | Wrist Roulette Dev | `dev.wristroulette.debug` | [Local build](../README.md#build-and-run) or Android CI artifact |
| Signed release | Wrist Roulette | `dev.wristroulette` | [Release draft or locally signed APK](RELEASE.md) |

Both variants can run side by side. For an update, use the same package and signing key as the installed build. The release workflow prepares the APK and checksum. Installation is a separate step on each watch.

## Run from Android Studio

1. Open the repository root and sync Gradle using the [build prerequisites](../README.md#build-and-run).
2. For an emulator, open **Device Manager**, create a round Wear OS virtual device and start it. For a physical watch, pair and connect it using the steps below.
3. Select the **app** configuration and the intended watch in the device selector. Click **Run**. Android Studio installs the debug build and starts **Wrist Roulette Dev**.

## Connect a physical watch over Wi-Fi

Install the latest **Android SDK Platform-Tools** through Android Studio’s SDK Manager. Connect the watch and computer to the same trusted Wi-Fi network.

1. On the watch, open **Settings → About watch → Software information**. On a Galaxy Watch, tap **Software version** five times to enable developer options. Other watches may use **Build number** instead.
2. Open **Developer options**, enable **ADB debugging** and **Wireless debugging**, then choose **Pair new device** or **Pair device with pairing code**.
3. Use the address and port shown on the pairing screen. Enter the code when prompted. On later connections, skip pairing if the computer is already paired.
4. Return to the main **Wireless debugging** screen. Use its current IP address and port for the connection. The pairing port and connection port can differ.

**Windows PowerShell**

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb version
$pair = Read-Host 'Pairing IP:port'
& $adb pair $pair
$watch = Read-Host 'Wireless debugging IP:port'
& $adb connect $watch
& $adb devices -l
```

**macOS or Linux**

With `adb` on your PATH, run these commands in a terminal. Enter each address when prompted.

```sh
adb version
read -r pair
adb pair "$pair"
read -r watch
adb connect "$watch"
adb devices -l
```

Find the watch in the device list and confirm its state is `device`. If it appears under a different serial, use that exact serial for the install commands. For an emulator, skip wireless pairing and use its serial, such as `emulator-5554`.

## Install or update with ADB

Run the commands from the repository root. The examples use a local debug build. The `-s` argument targets one device and `-r` preserves app data during a compatible update.

For a signed release, [verify the checksum](RELEASE.md#verify-and-distribute), then replace the first two assignments in the appropriate example below. In PowerShell use `$apk = Read-Host 'Full path to the signed APK'` and `$package = "dev.wristroulette"`. On macOS or Linux use `apk="$HOME/Downloads/WristRoulette-v0.7.0.apk"` with your actual filename and `package=dev.wristroulette`.

**Windows PowerShell**

```powershell
$apk = ".\app\build\outputs\apk\debug\app-debug.apk"
$package = "dev.wristroulette.debug"
& $adb -s $watch install -r $apk
& $adb -s $watch shell dumpsys package $package | Select-String 'versionName=|versionCode='
& $adb -s $watch shell am start -W -n "$package/dev.wristroulette.MainActivity"
```

**macOS or Linux**

```sh
apk=app/build/outputs/apk/debug/app-debug.apk
package=dev.wristroulette.debug
adb -s "$watch" install -r "$apk"
adb -s "$watch" shell dumpsys package "$package" | grep -E 'versionName=|versionCode='
adb -s "$watch" shell am start -W -n "$package/dev.wristroulette.MainActivity"
```

After `Success`, confirm the version and open the app from the watch launcher. For a wireless session, run `& $adb disconnect $watch` in PowerShell or `adb disconnect "$watch"` in a terminal. Turn off wireless debugging and ADB debugging on the watch when finished.

## Check the deployment

1. For an update, record the player count, theme, initials and spin preferences before installation. Confirm they survive the update.
2. With the watch offline, play a Classic round. Check that the pointer, winner and latest history entry agree.
3. Play a Party round. Check that **Skip** changes the prompt for the same player and **Done** returns to the wheel.
4. On a physical watch, check the two haptic switches independently. Return from Recents during a challenge and verify the same prompt appears.

## Troubleshooting

- **Connection refused or offline.** Wake the watch and reopen Wireless debugging. Check the current connection port and reconnect. If pairing expired, pair again with a new code.
- **Multiple devices.** Run `adb devices -l` and target the intended serial with `-s`. If using a new terminal, set the variables again.
- **Version downgrade.** Use a build with a version code at least as high as the installed version. Check the package version before updating.
- **Signature mismatch.** Obtain an APK signed with the original key. Older debug builds used the release ID. If you suspect one is installed, inspect `adb -s "$watch" shell dumpsys package dev.wristroulette` for the exact package and its `DEBUGGABLE` flag. Only uninstall a confirmed legacy debug copy if you accept losing its data. The current debug package can be installed alongside a signed release.

See [Wear OS debugging](https://developer.android.com/training/wearables/get-started/debugging) and [Android Debug Bridge](https://developer.android.com/tools/adb) for platform-specific details.
