package dev.wristroulette

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Text

private val charcoal = Color(0xff252528)

@Composable
internal fun PlayerPicker(
    diameter: Dp,
    count: Int,
    onStep: (Int) -> Unit,
    onDone: () -> Unit,
    onRules: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    val buttonSize = (diameter * .25f).coerceAtLeast(48.dp)
    val playerCount = pluralStringResource(R.plurals.player_count, count, count)
    val historyLabel = stringResource(R.string.open_history)
    val settingsLabel = stringResource(R.string.open_haptic_settings)
    val mint = wheelColors.first()

    Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
        // Each lit arc corresponds to the same numbered player on the wheel.
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension * .434f
            val stroke = Stroke(width = size.minDimension * .042f, cap = StrokeCap.Round)
            val step = 120f / playerRange.last
            repeat(playerRange.last) { index ->
                drawArc(
                    color = if (index < count) wheelColors[index] else charcoal,
                    startAngle = -150f + index * step + 4f,
                    sweepAngle = step - 8f,
                    useCenter = false,
                    topLeft = center - Offset(radius, radius),
                    size = Size(radius * 2, radius * 2),
                    style = stroke
                )
            }
        }
        Box(Modifier.offset(y = diameter * -.29f).size(diameter * .52f, 48.dp)
            .clickable(role = Role.Button, onClick = onRules), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.game_rules), fontSize = diameter.labelSize(.078f, .09f),
                fontWeight = FontWeight.Black, color = mint)
        }
        Row(
            Modifier.width(diameter * .86f).offset(y = diameter * -.025f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepButton(buttonSize, increase = false, enabled = count > playerRange.first) {
                onStep(-1)
            }
            Text(
                "$count", color = Color.White, fontWeight = FontWeight.Black,
                fontSize = diameter.labelSize(.265f, .32f), lineHeight = diameter.labelSize(.28f, .34f),
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = playerCount
                    liveRegion = LiveRegionMode.Polite
                }
            )
            StepButton(buttonSize, increase = true, enabled = count < playerRange.last) {
                onStep(1)
            }
        }
        Row(
            Modifier.offset(y = diameter * .24f),
            horizontalArrangement = Arrangement.spacedBy(diameter * .02f)
        ) {
            Button(
                onClick = onHistory,
                modifier = Modifier.size(buttonSize).semantics { contentDescription = historyLabel },
                colors = ButtonDefaults.buttonColors(backgroundColor = charcoal)
            ) {
                HistoryIcon(Modifier.size(buttonSize * .54f))
            }
            Button(
                onClick = onDone,
                modifier = Modifier.size(buttonSize),
                colors = ButtonDefaults.buttonColors(backgroundColor = mint)
            ) {
                Text(stringResource(R.string.ok), fontSize = diameter.labelSize(.09f, .116f),
                    fontWeight = FontWeight.Black, color = Color.Black)
            }
            Button(
                onClick = onSettings,
                modifier = Modifier.size(buttonSize).semantics { contentDescription = settingsLabel },
                colors = ButtonDefaults.buttonColors(backgroundColor = charcoal)
            ) {
                Canvas(Modifier.size(buttonSize * .52f)) {
                    val r = size.minDimension / 2
                    drawCircle(mint, r * .57f, style = Stroke(r * .44f))
                    repeat(8) { tooth ->
                        rotate(tooth * 45f) {
                            drawLine(mint, Offset(r, .28f * r), Offset(r, .16f * r),
                                r * .32f, StrokeCap.Round)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepButton(diameter: Dp, increase: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(if (increase) R.string.add_player else R.string.remove_player)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(diameter).semantics {
            contentDescription = label
        },
        colors = ButtonDefaults.buttonColors(backgroundColor = charcoal)
    ) {
        Canvas(Modifier.size(diameter * .4f)) {
            val color = if (enabled) wheelColors.first() else Color.DarkGray
            val width = size.width * .16f
            drawLine(color, Offset(0f, center.y), Offset(size.width, center.y), width, StrokeCap.Round)
            if (increase) {
                drawLine(color, Offset(center.x, 0f), Offset(center.x, size.height), width, StrokeCap.Round)
            }
        }
    }
}
