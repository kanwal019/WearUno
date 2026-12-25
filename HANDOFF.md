# Wear Uno project • Wrist Roulette
The previous Uno idea was dropped. The selected game is Wrist Roulette. First milestone is a playable Spin the Wheel with realistic slowdown and tactile feedback on a Galaxy Watch Ultra.
## State at handoff
Initial source only. Gradle could not resolve the Android application plugin in the original environment. Compilation and runtime behavior remain unverified. No tests yet. The wrapper is Gradle 8.9. Open this directory in Android Studio.
## Next steps
1. Sync, build and fix issues. Check local SDK configuration and Google Maven access if needed.
2. Add repeatable JVM tests for sector wrapping, every player count, landing inside the selected wedge and monotonic deceleration.
3. Check a round emulator for clipping, readable labels, tap targets, changing player count and rapid repeated taps. Confirm the twelve o'clock pointer matches the result. Verify ticks and final feedback on hardware.
4. Report verification and provide concise Windows setup and watch deployment steps.
## Prototype decisions open to revision
2 to 8 numbered players, 6 by default. Tap the count to edit. Tap Spin or Again. Each player has equal odds. The animation lasts 3.6 seconds. Uses local Compose state and SharedPreferences for now. MVVM and DataStore were discussed for expansion.
Future ideas only: Who Pays the Bill, Truth or Dare, Pass the Bomb, Reaction Battle and Random Challenges.
