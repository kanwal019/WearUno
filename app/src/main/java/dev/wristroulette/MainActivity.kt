package dev.wristroulette

import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.wear.compose.material.*
import kotlin.math.*

private val ink = Color(0xff10121a)
private val mint = Color(0xffa5ffce)
private val colors = listOf(mint,Color(0xffff895f),Color(0xffc6adff),Color(0xffffe376),
    Color(0xff7bdfff),Color(0xffff96b5),Color(0xffbfea66),Color(0xff94acff))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("game", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                Game(prefs.getInt("count", 6)) { prefs.edit().putInt("count", it).apply() }
            }
        }
    }
}

@Composable
private fun Game(initial: Int, save: (Int) -> Unit) {
    var count by rememberSaveable { mutableIntStateOf(initial) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var angle by rememberSaveable { mutableDoubleStateOf(-180.0 / count) }
    var spinning by remember { mutableStateOf(false) }
    var winner by rememberSaveable { mutableIntStateOf(0) }
    val view = LocalView.current
    BackHandler(editing) { editing = false }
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
            if (next != previous && now - lastTick > 75_000_000) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                lastTick = now
            }
            previous = next
        } while (t < 1)
        angle = angle.mod(360.0)
        winner = Wheel.sector(angle, count)
        spinning = false
        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        val d = minOf(maxWidth, maxHeight)
        if (editing) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PLAYERS", color = mint, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (step in listOf(-1, 1)) {
                        if (step == 1) Box(Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                            Text("$count", fontSize = 30.sp, fontWeight = FontWeight.Black)
                        }
                        Button(enabled = count + step in 2..8, onClick = {
                            count += step
                            save(count)
                            winner = 0
                            angle = -180.0 / count
                        }, modifier = Modifier.size(48.dp), colors = ButtonDefaults.buttonColors(backgroundColor = ink)) {
                            Text(if (step < 0) "−" else "+", color = if (count + step in 2..8) mint else Color.Gray, fontSize = 24.sp)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Button(onClick = { editing = false }, modifier = Modifier.size(48.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = mint)) { Text("OK", color = ink) }
            }
        } else {
            Dial(count, winner) { angle }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.width(d * .51f).height(d * .285f).clickable(enabled = !spinning, role = Role.Button,
                    onClickLabel = "Spin wheel") { winner = 0; spinning = true },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(if (winner > 0) "PLAYER $winner" else "WRIST", color = mint, fontSize = (d.value * .061f).sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    Text(when { spinning -> "•••"; winner > 0 -> "AGAIN"; else -> "SPIN" },
                        color = Color.White, fontSize = (d.value * .124f).sp, fontWeight = FontWeight.Black)
                }
                Box(Modifier.size(d * .49f, d * .21f).clip(CircleShape).background(Color(0xff282d39))
                    .clickable(enabled = !spinning, role = Role.Button) { editing = true }, contentAlignment = Alignment.Center) {
                    Text("$count players", color = Color.White, fontSize = (d.value * .068f).sp)
                }
            }
        }
    }
}

@Composable
private fun Dial(count: Int, winner: Int, rotation: () -> Double) {
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        color = ink.toArgb()
    } }
    Canvas(Modifier.fillMaxSize()) {
        val radius = size.minDimension * .48f
        val sweep = 360f / count
        val offset = rotation().toFloat() - 90f
        paint.textSize = radius * .19f
        repeat(count) { i ->
            val start = offset + i * sweep
            val radians = Math.toRadians((start + sweep / 2).toDouble())
            val c = colors[i]
            drawArc(if (winner == 0 || winner == i + 1) c else c.copy(alpha = .5f),
                start + 1f, sweep - 2f, true, center - Offset(radius, radius), Size(radius * 2, radius * 2))
            drawContext.canvas.nativeCanvas.drawText((i + 1).toString(),
                center.x + radius * .81f * cos(radians).toFloat(),
                center.y + radius * .81f * sin(radians).toFloat() - (paint.ascent() + paint.descent()) / 2, paint)
        }
        drawCircle(Color.Black, radius * .66f)
        drawCircle(ink, radius * .63f)
        drawPath(Path().apply {
            moveTo(center.x - radius * .1f, center.y - radius)
            lineTo(center.x + radius * .1f, center.y - radius)
            lineTo(center.x, center.y - radius * .87f)
            close()
        }, Color.Black)
    }
}
