package dev.wristroulette.phone

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.wristroulette.SpinState
import kotlin.math.cos
import kotlin.math.sin

private val colors = listOf(
    Color(0xff61f7a4), Color(0xffff7817), Color(0xffb989fa), Color(0xffffdc10),
    Color(0xff51baf8), Color(0xffff6479), Color(0xffbfea66), Color(0xff809aff)
)

@Composable
internal fun WheelScreen(
    game: SpinState, onSetup: () -> Unit, onStats: () -> Unit,
    onSpin: () -> Unit, onRestart: () -> Unit
) {
    val spinning = game.pending != null
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onSetup, enabled = !spinning) { Text(stringResource(R.string.setup)) }
            TextButton(onClick = onStats, enabled = !spinning) { Text(stringResource(R.string.stats)) }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (maxWidth > maxHeight * 1.5f) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    GameResult(game, Modifier.weight(1f).fillMaxHeight())
                    GameActions(game, onSpin, onRestart, Modifier.weight(1f))
                }
            } else {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    GameResult(game, Modifier.weight(1f).fillMaxWidth())
                    GameActions(game, onSpin, onRestart, Modifier.widthIn(max = 480.dp))
                }
            }
        }
    }
}

@Composable
private fun GameResult(game: SpinState, modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val diameter = minOf(maxWidth, maxHeight, 480.dp)
        val finalWinner = game.finalWinner
        if (finalWinner != null) {
            Text(stringResource(R.string.final_winner, finalWinner), color = colors[finalWinner - 1],
                style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
        } else {
            PhoneDial(game, Modifier.size(diameter))
            if (game.winner != 0) {
                Text(stringResource(R.string.winner, game.winner), color = colors[game.winner - 1],
                    fontSize = with(androidx.compose.ui.platform.LocalDensity.current) {
                        minOf(24.dp, diameter * .075f).toSp()
                    }, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun GameActions(game: SpinState, onSpin: () -> Unit, onRestart: () -> Unit, modifier: Modifier) {
    val spinning = game.pending != null
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        game.round?.let {
            Text(stringResource(R.string.round, it, game.remaining.size), Modifier.padding(vertical = 8.dp))
        }
        Button(onClick = if (game.finalWinner != null) onRestart else onSpin, enabled = !spinning,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(56.dp)) {
            Text(stringResource(when {
                spinning -> R.string.spinning
                game.finalWinner != null -> R.string.restart
                game.winner != 0 -> R.string.again
                else -> R.string.spin
            }), style = MaterialTheme.typography.titleMedium)
        }
        if (game.finalWinner == null) {
            TextButton(onClick = onRestart, enabled = !spinning && game.completedSpins > 0) {
                Text(stringResource(R.string.restart))
            }
        }
    }
}

@Composable
private fun PhoneDial(game: SpinState, modifier: Modifier) {
    val spin = game.pending
    var angle by remember(spin, game.angle) {
        mutableDoubleStateOf(spin?.angleAt(SystemClock.elapsedRealtime()) ?: game.angle)
    }
    LaunchedEffect(spin) {
        if (spin != null) {
            while (true) {
                angle = withFrameMillis { spin.angleAt(SystemClock.elapsedRealtime()) }
            }
        }
    }
    val paint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }
    Canvas(modifier) {
        val radius = size.minDimension * .47f
        val sweep = 360f / game.players.size
        val ring = radius * .38f
        val track = radius - ring / 2
        val bounds = Size(track * 2, track * 2)
        paint.textSize = radius * .27f
        val baseline = -(paint.ascent() + paint.descent()) / 2
        game.players.forEachIndexed { index, player ->
            val start = angle.toFloat() - 90f + index * sweep
            val alpha = if (game.winner == 0 || game.winner == player) 1f else .55f
            drawArc(colors[player - 1].copy(alpha = alpha), start + 1.5f, sweep - 3f, false,
                topLeft = center - Offset(track, track), size = bounds, style = Stroke(ring))
            val middle = Math.toRadians((start + sweep / 2).toDouble())
            drawContext.canvas.nativeCanvas.drawText(player.toString(),
                center.x + track * cos(middle).toFloat(),
                center.y + track * sin(middle).toFloat() + baseline, paint)
        }
        val pointer = Path().apply {
            moveTo(center.x - radius * .08f, center.y - radius * 1.05f)
            lineTo(center.x + radius * .08f, center.y - radius * 1.05f)
            lineTo(center.x, center.y - radius * .9f)
            close()
        }
        drawPath(pointer, Color.Black, style = Stroke(radius * .035f))
        drawPath(pointer, Color.White)
    }
}

@Composable
internal fun StatisticsScreen(game: SpinState, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.stats), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.spins, game.completedSpins))
        game.round?.let { Text(stringResource(R.string.round, it, game.remaining.size)) }
        game.selections.forEachIndexed { index, count ->
            Text(stringResource(R.string.selection_count, index + 1, count), color = colors[index])
        }
        if (game.history.isNotEmpty()) {
            Text(stringResource(R.string.history), style = MaterialTheme.typography.titleMedium)
            Text(game.history.joinToString("  ·  "))
        }
        Button(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}
