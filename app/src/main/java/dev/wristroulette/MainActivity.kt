package dev.wristroulette

import android.os.Bundle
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

private const val RESULT_AWAKE_MS = 5_000L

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
    var count by rememberSaveable { mutableIntStateOf(initial) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    var history by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var angle by rememberSaveable { mutableDoubleStateOf(-180.0 / count) }
    var spinning by remember { mutableStateOf(false) }
    var winner by rememberSaveable { mutableIntStateOf(0) }
    var holdingResult by remember { mutableStateOf(false) }
    val view = LocalView.current
    val openHistory = {
        holdingResult = false
        panel = Panel.HISTORY
    }
    BackHandler(editing || panel != null) {
        if (panel != null) panel = null else editing = false
    }
    if (spinning || holdingResult) {
        // The visible window owns this request. Wear OS handles idle time otherwise.
        DisposableEffect(view) {
            val previous = view.keepScreenOn
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = previous }
        }
    }
    if (holdingResult) {
        // Replay or opening the editor removes this effect and cancels its timer.
        LaunchedEffect(Unit) {
            delay(RESULT_AWAKE_MS)
            holdingResult = false
        }
    }
    LaunchedEffect(spinning) {
        if (!spinning) return@LaunchedEffect
        val start = angle
        val distance = Wheel.travel(start, count)
        val epoch = withFrameNanos { it }
        var lastTick = epoch
        var previous = Wheel.sector(start, count)
        do {
            val now = withFrameNanos { it }
            val t = (now - epoch) / 3_600_000_000.0
            angle = start + distance * Wheel.progress(t)
            val next = Wheel.sector(angle, count)
            if (haptics.ticks && next != previous && now - lastTick > 75_000_000) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                lastTick = now
            }
            previous = next
        } while (t < 1)
        angle = angle.mod(360.0)
        winner = Wheel.sector(angle, count)
        history = recordSpin(history, winner)
        holdingResult = true
        spinning = false
        if (haptics.winner) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        val d = minOf(maxWidth, maxHeight)
        if (panel == Panel.HISTORY) {
            HistoryScreen(d, history) { panel = null }
        } else if (panel == Panel.HAPTICS) {
            HapticsScreen(d, haptics, onHapticsChange) { panel = null }
        } else if (editing) {
            PlayerPicker(
                diameter = d,
                count = count,
                onStep = { step ->
                    val next = count + step
                    if (next in playerRange) {
                        count = next
                        save(next)
                        history = emptyList()
                        winner = 0
                        angle = -180.0 / next
                    }
                },
                onDone = { editing = false },
                onHistory = openHistory,
                onSettings = { panel = Panel.HAPTICS }
            )
        } else {
            // Only a fresh result gets a timeline. Replay cancels it immediately.
            val celebration = if (holdingResult) {
                val clock = remember { Animatable(0f) }
                LaunchedEffect(clock) {
                    clock.animateTo(1f, tween(1_200, easing = LinearEasing))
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
                    onSpin = { holdingResult = false; winner = 0; spinning = true },
                    onEdit = { holdingResult = false; editing = true })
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
    val density = LocalDensity.current
    fun scaled(fraction: Float) = with(density) { (diameter * fraction).toSp() }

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
                    color = accent, fontSize = scaled(.065f), lineHeight = scaled(.072f),
                    fontWeight = FontWeight.Black, maxLines = 1,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        .graphicsLayer {
                            val scale = Celebration.labelScale(celebration?.value ?: 1f)
                            scaleX = scale
                            scaleY = scale
                        }
                )
                val size = scaled(if (winner > 0) .144f else .17f)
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
                Modifier.size(diameter * .34f, diameter * .112f)
                    .clip(CircleShape).background(Color(0xff252528)),
                contentAlignment = Alignment.Center
            ) {
                Text(pluralStringResource(R.plurals.player_count, count, count),
                    color = if (spinning) Color.Gray else Color.White,
                    fontSize = scaled(.054f), fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}
