package dev.wristroulette

import android.os.Bundle
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.core.content.edit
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
import androidx.compose.ui.platform.LocalContext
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
private enum class Panel { HISTORY, SETTINGS, HAPTICS, RULES, STATS, APPEARANCE }
private enum class PlayMode { CHOOSE, CATEGORIES, CLASSIC, PARTY, PARTY_CELEBRATION, CHALLENGE }
private const val CELEBRATION_MS = 1_200L
private const val RESULT_AWAKE_MS = 5_000L
private const val PACK_ASSET = "packs/party-essentials.en.json"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("game", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                var feedback by remember {
                    mutableStateOf(SpinSettings(
                        duration = SpinDuration.entries.find { it.name == prefs.getString("spinDuration", null) }
                            ?: SpinDuration.STANDARD,
                        celebrate = prefs.getBoolean("celebrate", true),
                        ticks = prefs.getBoolean("spinTicks", true),
                        winner = prefs.getBoolean("winnerHaptic", true)
                    ))
                }
                var appearance by remember {
                    mutableStateOf(Appearance(
                        theme = WheelTheme.entries.find { it.name == prefs.getString("theme", null) }
                            ?: WheelTheme.ORIGINAL,
                        initials = List(playerRange.last) { prefs.getString("initials$it", "").orEmpty() }
                    ))
                }
                Game(
                    appearance = appearance,
                    onAppearanceChange = { updated ->
                        appearance = updated
                        prefs.edit {
                            putString("theme", updated.theme.name)
                            updated.initials.forEachIndexed { index, value -> putString("initials$index", value) }
                        }
                    },
                    initial = remember { prefs.getInt("count", 6) },
                    save = { prefs.edit().putInt("count", it).apply() },
                    feedback = feedback,
                    onFeedbackChange = {
                        feedback = it
                        prefs.edit {
                            putString("spinDuration", it.duration.name)
                            putBoolean("celebrate", it.celebrate)
                            putBoolean("spinTicks", it.ticks)
                            putBoolean("winnerHaptic", it.winner)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun Game(
    appearance: Appearance,
    onAppearanceChange: (Appearance) -> Unit,
    initial: Int,
    save: (Int) -> Unit,
    feedback: SpinSettings,
    onFeedbackChange: (SpinSettings) -> Unit
) {
    var game by rememberSaveable { mutableStateOf(SpinState(initial)) }
    var mode by rememberSaveable { mutableStateOf(PlayMode.CHOOSE) }
    var selection by rememberSaveable { mutableStateOf(PartySelection()) }
    var session by rememberSaveable { mutableStateOf(ChallengeSession()) }
    val context = LocalContext.current
    val pack by remember(context) { lazy { ChallengePack.read(context.assets.open(PACK_ASSET)) } }
    val count = game.count
    val labels = remember(count, appearance.initials) { playerLabels(count, appearance.initials) }
    val colors = appearance.theme.colors
    var editing by rememberSaveable { mutableStateOf<Int?>(null) }
    var draftCount by rememberSaveable { mutableStateOf<Int?>(null) }
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    val spin = game.pending
    val spinning = spin != null
    val winner = game.winner
    val resultAt = game.resultAt
    val celebratingParty = mode == PlayMode.PARTY_CELEBRATION
    val finishChallenge = {
        game = game.copy(resultAt = null)
        mode = PlayMode.PARTY
    }
    var angle by remember(spin, game.angle) {
        mutableDoubleStateOf(spin?.angleAt(SystemClock.elapsedRealtime()) ?: game.angle)
    }
    val view = LocalView.current
    val openHistory = {
        game = game.copy(resultAt = null)
        panel = Panel.HISTORY
    }
    BackHandler(mode != PlayMode.CHOOSE && !spinning) {
        when {
            mode == PlayMode.CHALLENGE || celebratingParty -> finishChallenge()
            editing != null -> editing = null
            panel == Panel.STATS -> panel = Panel.RULES
            panel == Panel.RULES || panel == Panel.HAPTICS || panel == Panel.APPEARANCE -> panel = Panel.SETTINGS
            panel != null -> panel = null
            draftCount != null -> draftCount = null
            else -> {
                game = game.copy(resultAt = null)
                mode = PlayMode.CHOOSE
            }
        }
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
    if (celebratingParty) {
        LaunchedEffect(resultAt) {
            if (resultAt != null) delay(resultAt + CELEBRATION_MS - SystemClock.elapsedRealtime())
            mode = PlayMode.CHALLENGE
        }
    }
    LaunchedEffect(spin) {
        if (spin == null) return@LaunchedEffect
        var lastTick = SystemClock.elapsedRealtime()
        val sectors = game.players.size
        var previous = Wheel.sector(angle, sectors)
        while (true) {
            val now = withFrameMillis { SystemClock.elapsedRealtime() }
            val updated = game.finish(now)
            if (updated.pending == null) {
                game = updated
                if (mode == PlayMode.PARTY) {
                    val selector = ChallengeSelector(pack, session = session)
                    selector.draw(updated.winner, selection.level, selection.categoryId)
                    session = selector.snapshot()
                    mode = if (feedback.celebrate) PlayMode.PARTY_CELEBRATION else PlayMode.CHALLENGE
                }
                if (feedback.winner) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                break
            }
            angle = spin.angleAt(now)
            val next = Wheel.sector(angle, sectors)
            if (feedback.ticks && next != previous && now - lastTick > 75) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                lastTick = now
            }
            previous = next
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        val d = minOf(maxWidth, maxHeight)
        if (mode == PlayMode.CHOOSE) {
            PlayModePicker(d, onClassic = { mode = PlayMode.CLASSIC },
                onParty = { mode = PlayMode.CATEGORIES })
        } else if (mode == PlayMode.CATEGORIES) {
            CategoryPicker(d, pack.categories, selection.level,
                onLevel = { selection = selection.copy(level = it) },
                onCategory = {
                    selection = selection.copy(categoryId = it)
                    mode = PlayMode.PARTY
                })
        } else if (mode == PlayMode.CHALLENGE) {
            val turn = checkNotNull(session.current)
            ChallengeScreen(d, turn, pack.categories.getValue(turn.challenge.categoryId),
                labels[turn.player - 1], colors[turn.player - 1],
                onSkip = {
                    val selector = ChallengeSelector(pack, session = session)
                    selector.skip()
                    session = selector.snapshot()
                },
                onDone = finishChallenge)
        } else if (panel == Panel.HISTORY) {
            HistoryScreen(d, game.history, labels, colors) { panel = null }
        } else if (panel == Panel.SETTINGS) {
            SettingsScreen(d, onRules = { panel = Panel.RULES },
                onCustomize = { panel = Panel.APPEARANCE }, onHaptics = { panel = Panel.HAPTICS })
        } else if (panel == Panel.APPEARANCE) {
            val index = editing
            if (index == null) {
                AppearanceScreen(d, appearance, draftCount ?: count,
                    onTheme = { onAppearanceChange(appearance.copy(theme = it)) },
                    onEdit = { editing = it })
            } else {
                InitialsEditor(d, index, appearance.initials[index]) { value ->
                    val updated = appearance.initials.toMutableList()
                    updated[index] = value
                    onAppearanceChange(appearance.copy(initials = updated))
                    editing = null
                }
            }
        } else if (panel == Panel.HAPTICS) {
            SpinSettingsScreen(d, feedback, onFeedbackChange) { panel = Panel.SETTINGS }
        } else if (panel == Panel.STATS) {
            StatsScreen(d, game, labels, colors) { panel = Panel.RULES }
        } else if (panel == Panel.RULES) {
            RulesScreen(d, game.rule, onStats = { panel = Panel.STATS }, onSelect = { rule ->
                if (rule != game.rule) game = game.restart(rule)
                panel = Panel.SETTINGS
            }, onRestart = {
                game = game.restart()
                draftCount = null
                panel = null
            })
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
                colors = colors,
                onSettings = { panel = Panel.SETTINGS }
            )
        } else {
            // Only a fresh result gets a timeline. Replay cancels it immediately.
            val celebration = if (resultAt != null && feedback.celebrate) {
                val clock = remember(resultAt) {
                    val elapsed = SystemClock.elapsedRealtime() - resultAt
                    Animatable((elapsed / CELEBRATION_MS.toFloat()).coerceIn(0f, 1f))
                }
                LaunchedEffect(clock) {
                    val remaining = ((1f - clock.value) * CELEBRATION_MS).toInt()
                    if (remaining > 0) clock.animateTo(1f, tween(remaining, easing = LinearEasing))
                }
                clock.asState()
            } else null
            Box(
                Modifier.fillMaxSize().pointerInput(spinning, celebratingParty) {
                    if (spinning || celebratingParty) return@pointerInput
                    var travel = 0f
                    detectVerticalDragGestures(
                        onDragStart = { travel = 0f },
                        onDragEnd = { if (travel < -size.height * .14f) openHistory() }
                    ) { _, delta -> travel += delta }
                },
                contentAlignment = Alignment.Center
            ) {
                if (game.finalWinner == null) {
                    Dial(game.players, labels, colors, winner, spinning, celebration) { angle }
                }
                val party = if (mode == PlayMode.PARTY) {
                    val category = selection.categoryId?.let { pack.categories.getValue(it) }
                        ?: stringResource(R.string.surprise_me)
                    stringResource(R.string.party_spin_action, levelLabel(selection.level), category)
                } else null
                WheelControls(d, game, labels, colors, spinning, celebration, party, celebratingParty,
                    onSpin = {
                        game = if (game.finalWinner != null) game.restart()
                        else game.start(SystemClock.elapsedRealtime(), duration = feedback.duration)
                    },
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
    game: SpinState,
    labels: List<String>,
    colors: List<Color>,
    spinning: Boolean,
    celebration: State<Float>?,
    partySpinLabel: String?,
    celebratingParty: Boolean,
    onSpin: () -> Unit,
    onEdit: () -> Unit
) {
    val finalWinner = game.finalWinner
    val winner = finalWinner ?: game.winner
    val accent = if (winner > 0) colors[winner - 1] else mint
    // Keep the labels within the circular hub, even on smaller screens.

    Column(
        modifier = Modifier.offset(y = diameter * .026f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.size(diameter * .52f, diameter * .27f)
                .clickable(enabled = !spinning && !celebratingParty, role = Role.Button,
                    onClickLabel = if (finalWinner != null) stringResource(R.string.restart)
                    else partySpinLabel ?: stringResource(R.string.spin_action), onClick = onSpin),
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
                    if (winner > 0) stringResource(R.string.named_winner, labels[winner - 1])
                    else stringResource(if (partySpinLabel != null) R.string.wheel_party else R.string.wheel_title),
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
                val size = if (finalWinner != null) diameter.labelSize(.085f, .10f)
                    else if (winner > 0) diameter.labelSize(.13f, .15f)
                    else diameter.labelSize(.15f, .18f)
                Text(
                    stringResource(when {
                        finalWinner != null -> R.string.restart
                        winner > 0 -> R.string.wheel_again
                        else -> R.string.wheel_spin
                    }),
                    color = Color.White, fontSize = size, lineHeight = size,
                    fontWeight = FontWeight.Black, letterSpacing = (-.035).em, maxLines = 1
                )
            }
        }
        Box(
            Modifier.size(diameter * .38f, diameter * .17f)
                .clickable(enabled = !spinning && !celebratingParty, role = Role.Button, onClick = onEdit),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(diameter * .37f, diameter * .12f)
                    .clip(CircleShape).background(Color(0xff252528)),
                contentAlignment = Alignment.Center
            ) {
                Text(when {
                    finalWinner != null -> stringResource(R.string.final_winner)
                    game.rule != RoundRule.INDEPENDENT -> stringResource(R.string.round_progress, game.remaining.size)
                    else -> pluralStringResource(R.plurals.player_count, game.count, game.count)
                },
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
