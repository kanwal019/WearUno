# Wrist Roulette

Wrist Roulette is an offline party game for **2–8 players** sharing one Wear OS watch. Designed for the round Galaxy Watch Ultra display, it picks a player with a spin of the wheel. No phone, account or network connection is needed to play.

## How to play

1. Give each player a number starting at 1. The game starts with six players and remembers the last count on the watch.
2. Tap the player count, adjust it with **−** or **+**, then tap **OK**.
3. Tap **Spin**. Every player has an equal chance. The wheel slows to a stop over 3.6 seconds, and the controls stay disabled during the spin.
4. The pointer at twelve o’clock marks the winner. The same number appears in the center. Tap **Again** for another round.

## Build and run

Open the repository root in Android Studio. Set the Gradle JDK to **17** and install **Android SDK Platform 35** through SDK Manager. The bundled Gradle 8.9 wrapper downloads dependencies on first use.

Run the test and debug build tasks from the repository root.

**Windows PowerShell**

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

**macOS or Linux**

```sh
sh ./gradlew testDebugUnitTest assembleDebug
```

The debug APK, Android’s installable app package, is written to `app/build/outputs/apk/debug/app-debug.apk`.

To try the game, select a round Wear OS emulator or a watch running Android API 30 or higher in Android Studio and run the **app** configuration. For a physical watch, enable wireless debugging in Developer options and pair it with Android Studio over the same Wi-Fi network.

## How it works

- [MainActivity.kt](app/src/main/java/dev/wristroulette/MainActivity.kt) draws the wheel with Compose for Wear OS, handles taps and requests haptic ticks during the spin followed by a confirmation pulse. It saves the player count in SharedPreferences, Android’s local key-value store.
- [Wheel.kt](app/src/main/java/dev/wristroulette/Wheel.kt) contains the pure Kotlin math. It picks a player uniformly, chooses a landing point away from the wedge boundaries and calculates the slowdown independently of rendering.

## Verification status

The current branch has no automated tests yet. A successful build, round-screen layout and pointer alignment still need verification. Check the timing and feel of the haptics on a physical watch. See [HANDOFF.md](HANDOFF.md) for the milestone checklist.
