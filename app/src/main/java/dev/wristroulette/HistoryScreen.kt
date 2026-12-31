package dev.wristroulette

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Text

@Composable
internal fun HistoryIcon(modifier: Modifier) {
    Canvas(modifier) {
        val d = size.minDimension
        val color = wheelColors.first()
        val width = d * .085f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color, Offset(x1 * d, y1 * d), Offset(x2 * d, y2 * d), width, StrokeCap.Round)
        }
        drawArc(color, 190f, 320f, false, Offset(.14f * d, .1f * d), Size(.8f * d, .8f * d),
            style = Stroke(width, cap = StrokeCap.Round))
        line(.04f, .28f, .14f, .45f)
        line(.14f, .45f, .31f, .35f)
        line(.54f, .29f, .54f, .5f)
        line(.54f, .5f, .68f, .6f)
    }
}

@Composable
internal fun HistoryScreen(
    diameter: Dp, history: List<Int>, labels: List<String>, colors: List<Color>, onBack: () -> Unit
) {
    val mint = wheelColors.first()
    Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.history_title), modifier = Modifier.offset(y = diameter * -.332f),
            color = mint, fontWeight = FontWeight.Black, fontSize = diameter.labelSize(.08f, .1f))
        if (history.isEmpty()) {
            Column(Modifier.offset(y = diameter * -.04f), horizontalAlignment = Alignment.CenterHorizontally) {
                HistoryIcon(Modifier.size(diameter * .18f))
                Spacer(Modifier.height(diameter * .04f))
                Text(stringResource(R.string.history_empty), color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = diameter.labelSize(.083f))
            }
        } else {
            Text(stringResource(R.string.history_order), modifier = Modifier.offset(y = diameter * -.24f),
                color = Color.LightGray, fontSize = diameter.labelSize(.062f, .078f))
            Column(
                Modifier.offset(y = diameter * -.02f),
                verticalArrangement = Arrangement.spacedBy(diameter * .02f)
            ) {
                repeat(2) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(diameter * .02f)) {
                        repeat(HISTORY_LIMIT / 2) { column ->
                            val index = row * (HISTORY_LIMIT / 2) + column
                            val player = history.getOrNull(index)
                            val color = if (player == null) Color(0xff202025) else colors[player - 1]
                            Box(Modifier.size(diameter * .146f).background(color, CircleShape),
                                contentAlignment = Alignment.Center) {
                                if (player != null) {
                                    val result = if (index == 0) {
                                        stringResource(R.string.history_latest, player)
                                    } else {
                                        pluralStringResource(R.plurals.history_result, index, index, player)
                                    }
                                    val label = labels[player - 1]
                                    val size = if (label.length == 1) diameter.labelSize(.092f, .124f)
                                        else diameter.labelSize(.052f, .057f)
                                    Text(label, color = Color.Black, fontWeight = FontWeight.Black,
                                        fontSize = size, modifier = Modifier.clearAndSetSemantics {
                                            contentDescription = if (label == "$player") result else "$result, $label"
                                        })
                                }
                            }
                        }
                    }
                }
            }
        }
        Box(
            Modifier.offset(y = diameter * .292f)
                .size(diameter * .44f, (diameter * .22f).coerceAtLeast(48.dp))
                .clip(CircleShape).background(mint)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.back), fontSize = diameter.labelSize(.079f),
                fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}
