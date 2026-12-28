package dev.wristroulette

import android.os.Bundle
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.wear.compose.material.*
import kotlinx.coroutines.delay

private val mint = wheelColors.first()
private enum class Panel { HISTORY, HAPTICS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("game", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                var haptics by remember {
                    mutableStateOf(HapticSettings(
                        ticks = prefs.getBoolean("spinTicks", true),
                        winner = prefs.getBoolean("winnerHaptic", true)
                    ))
                }
                Game(
                    initial = remember { prefs.getInt("count", 6) },
                    save = { prefs.edit().putInt("count", it).apply() },
                    haptics = haptics,
                    onHapticsChange = {
                        haptics = it
                        prefs.edit().putBoolean("spinTicks", it.ticks)
                            .putBoolean("winnerHaptic", it.winner).apply()
                    }
                )
            }
        }
    }
}

@Composable
private fun Game(
    initial: Int,
    save: (Int) -> Unit,
    haptics: HapticSettings,
    onHapticsChange: (HapticSettings) -> Unit
) {
    var game by rememberSaveable { mutableStateOf(SpinState(initial)) }
    val count = game.count
    var draftCount by rememberSaveable { mutableStateOf<Int?>(null) }
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    val spin = game.pending
    val spinning = spin != null
    val winner = game.winner
    val resultAt = game.resultAt
    var angle by remember(spin, game.angle) {
        mutableDoubleStateOf(spin?.angleAt(SystemClock.elapsedRealtime()) ?: game.angle)
    }
    val view = LocalView.current
    val openHistory = {
        game = game.copy(resultAt = null)
        panel = Panel.HISTORY
    }
    BackHandler(draftCount != null || panel != null) {
        if (panel != null) panel = null else draftCount = null
    }
    if (spinning || resultAt != null) {
        // The visible window owns this request. Wear OS handles idle time otherwise.
        DisposableEffect(view) {
            val previous = view.keepScreenOn
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = previous }
        }
    }
    if (resultAt != null) {
        LaunchedEffect(resultAt) {
            delay(resultAt + RESULT_AWAKE_MS - SystemClock.elapsedRealtime())
            game = game.copy(resultAt = null)
        }
    }
    LaunchedEffect(spin) {
        if (spin == null) return@LaunchedEffect
        var lastTick = SystemClock.elapsedRealtime()
        var previous = Wheel.sector(angle, count)
        while (true) {
            val now = withFrameMillis { SystemClock.elapsedRealtime() }
            val updated = game.finish(now)
            if (updated.pending == null) {
                game = updated
                if (haptics.winner) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                break
            }
            angle = spin.angleAt(now)
            val next = Wheel.sector(angle, count)
            if (haptics.ticks && next != previous && now - lastTick > 75) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                lastTick = now
            }
            previous = next
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        val d = minOf(maxWidth, maxHeight)
        if (panel == Panel.HISTORY) {
            HistoryScreen(d, game.history) { panel = null }
        } else if (panel == Panel.HAPTICS) {
            HapticsScreen(d, haptics, onHapticsChange) { panel = null }
        } else if (draftCount != null) {
            PlayerPicker(
                diameter = d,
                count = draftCount ?: count,
                onStep = { step ->
                    draftCount?.let { draftCount = previewCount(it, step) }
                },
                onDone = {
                    val confirmed = game.confirmCount(draftCount ?: count)
                    if (confirmed.count != game.count) {
                        game = confirmed
                        save(confirmed.count)
                    }
                    draftCount = null
                },
                onHistory = openHistory,
                onSettings = { panel = Panel.HAPTICS }
            )
        } else {
            // Only a fresh result gets a timeline. Replay cancels it immediately.
            val celebration = if (resultAt != null) {
                val clock = remember(resultAt) {
                    val elapsed = SystemClock.elapsedRealtime() - resultAt
                    Animatable((elapsed / 1_200f).coerceIn(0f, 1f))
                }
                LaunchedEffect(clock) {
                    val remaining = ((1f - clock.value) * 1_200).toInt()
                    if (remaining > 0) clock.animateTo(1f, tween(remaining, easing = LinearEasing))
                }
                clock.asState()
            } else null
            Box(
                Modifier.fillMaxSize().pointerInput(spinning) {
                    if (spinning) return@pointerInput
                    var travel = 0f
                    detectVerticalDragGestures(
                        onDragStart = { travel = 0f },
                        onDragEnd = { if (travel < -size.height * .14f) openHistory() }
                    ) { _, delta -> travel += delta }
                },
                contentAlignment = Alignment.Center
            ) {
                Dial(count, winner, spinning, celebration) { angle }
                WheelControls(d, count, winner, spinning, celebration,
                    onSpin = { game = game.start(SystemClock.elapsedRealtime()) },
                    onEdit = {
                        game = game.copy(resultAt = null)
                        draftCount = game.count
                    })
            }
        }
    }
}

@Composable
private fun WheelControls(
    diameter: Dp,
    count: Int,
    winner: Int,
    spinning: Boolean,
    celebration: State<Float>?,
    onSpin: () -> Unit,
    onEdit: () -> Unit
) {
    val accent = if (winner > 0) wheelColors[winner - 1] else mint
    // Keep the labels within the circular hub, even on smaller screens.

    Column(
        modifier = Modifier.offset(y = diameter * .026f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.size(diameter * .52f, diameter * .27f)
                .clickable(enabled = !spinning, role = Role.Button,
                    onClickLabel = stringResource(R.string.spin_action), onClick = onSpin),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (spinning) {
                val spinningLabel = stringResource(R.string.spinning)
                Row(Modifier.semantics { contentDescription = spinningLabel },
                    horizontalArrangement = Arrangement.spacedBy(diameter * .028f)) {
                    repeat(3) { Box(Modifier.size(diameter * .062f).background(mint, CircleShape)) }
                }
            } else {
                Text(
                    if (winner > 0) stringResource(R.string.wheel_winner, winner)
                    else stringResource(R.string.wheel_title),
                    color = accent, fontSize = diameter.labelSize(.061f, .076f),
                    lineHeight = diameter.labelSize(.068f, .082f),
                    fontWeight = FontWeight.Black, maxLines = 1,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        .graphicsLayer {
                            val scale = Celebration.labelScale(celebration?.value ?: 1f)
                            scaleX = scale
                            scaleY = scale
                        }
                )
                val size = if (winner > 0) diameter.labelSize(.13f, .15f)
                    else diameter.labelSize(.15f, .18f)
                Text(
                    stringResource(if (winner > 0) R.string.wheel_again else R.string.wheel_spin),
                    color = Color.White, fontSize = size, lineHeight = size,
                    fontWeight = FontWeight.Black, letterSpacing = (-.035).em, maxLines = 1
                )
            }
        }
        Box(
            Modifier.size(diameter * .38f, diameter * .17f)
                .clickable(enabled = !spinning, role = Role.Button, onClick = onEdit),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(diameter * .37f, diameter * .12f)
                    .clip(CircleShape).background(Color(0xff252528)),
                contentAlignment = Alignment.Center
            ) {
                Text(pluralStringResource(R.plurals.player_count, count, count),
                    color = if (spinning) Color.Gray else Color.White,
                    fontSize = diameter.labelSize(.051f, .063f), fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

// Start in sp so system font scaling applies. Cap only labels with fixed space.
@Composable
internal fun Dp.labelSize(fraction: Float, limit: Float? = null): TextUnit {
    val preferred = (value * fraction).sp
    return if (limit == null) preferred else with(LocalDensity.current) {
        if (preferred.toDp() <= this@labelSize * limit) preferred else (this@labelSize * limit).toSp()
    }
}
