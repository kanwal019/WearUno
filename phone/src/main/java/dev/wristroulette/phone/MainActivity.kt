package dev.wristroulette.phone

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import dev.wristroulette.ChallengePack
import dev.wristroulette.ChallengeSelector
import dev.wristroulette.ChallengeSession
import dev.wristroulette.PartySelection
import dev.wristroulette.RoundRule
import dev.wristroulette.SpinState

private enum class Screen { SETUP, WHEEL, CHALLENGE, STATISTICS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        val pack = ChallengePack.read(assets.open("packs/party-essentials.en.json"))
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xff61f7a4), onPrimary = Color.Black,
                background = Color(0xff101114), surface = Color(0xff202226)
            )) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PhoneGame(pack)
                }
            }
        }
    }
}

@Composable
private fun PhoneGame(pack: ChallengePack) {
    var screen by rememberSaveable { mutableStateOf(Screen.SETUP) }
    var game by rememberSaveable { mutableStateOf(SpinState(6)) }
    var party by rememberSaveable { mutableStateOf(false) }
    var selection by rememberSaveable { mutableStateOf(PartySelection()) }
    var session by rememberSaveable { mutableStateOf(ChallengeSession()) }
    val spin = game.pending
    val view = LocalView.current
    val back = {
        screen = if (screen == Screen.WHEEL) Screen.SETUP else Screen.WHEEL
    }
    BackHandler(screen != Screen.SETUP) { if (spin == null) back() }
    if (spin != null) {
        DisposableEffect(view) {
            val previous = view.keepScreenOn
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = previous }
        }
    }
    // A restored spin keeps its original draw and elapsed-realtime deadline.
    LaunchedEffect(spin) {
        if (spin == null) return@LaunchedEffect
        while (game.pending != null) {
            val now = withFrameMillis { SystemClock.elapsedRealtime() }
            game = game.finish(now)
        }
        if (party) {
            val selector = ChallengeSelector(pack, session = session)
            selector.draw(game.winner, selection.level, selection.categoryId)
            session = selector.snapshot()
            screen = Screen.CHALLENGE
        }
    }
    Box(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center) {
        when (screen) {
            Screen.SETUP -> SetupScreen(
                game, party, selection, pack.categories,
                onCount = { game = game.confirmCount(it) },
                onParty = { party = it },
                onRule = { game = game.restart(it) },
                onSelection = { selection = it },
                onStart = {
                    game = game.restart()
                    session = ChallengeSession()
                    screen = Screen.WHEEL
                }
            )
            Screen.WHEEL -> WheelScreen(
                game, onSetup = back, onStats = { screen = Screen.STATISTICS },
                onSpin = { game = game.start(SystemClock.elapsedRealtime()) },
                onRestart = {
                    game = game.restart()
                    session = ChallengeSession()
                }
            )
            Screen.CHALLENGE -> ChallengeScreen(
                checkNotNull(session.current), pack.categories,
                onSkip = {
                    val selector = ChallengeSelector(pack, session = session)
                    selector.skip()
                    session = selector.snapshot()
                },
                onDone = back
            )
            Screen.STATISTICS -> StatisticsScreen(game, back)
        }
    }
}
