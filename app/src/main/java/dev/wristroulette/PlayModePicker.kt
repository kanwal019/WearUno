package dev.wristroulette

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Text
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState

private val charcoal = Color(0xff252528)
private val mint = wheelColors.first()

@Composable
internal fun PlayModePicker(diameter: Dp, onClassic: () -> Unit, onParty: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(diameter * .022f)
    ) {
        Canvas(Modifier.size(diameter * .46f, diameter * .11f)) {
            val radius = size.width * .44f
            val thickness = size.height * .76f
            val arc = Size(radius * 2, radius * 2)
            val colors = listOf(4, 0, 3, 1, 5, 2)
            colors.forEachIndexed { index, color ->
                drawArc(wheelColors[color], 221f + index * 17f, 13f, false,
                    Offset(size.width / 2 - radius, thickness / 2), arc, style = Stroke(thickness))
            }
        }
        Text(stringResource(R.string.play_mode), color = Color.White,
            fontWeight = FontWeight.Black, fontSize = diameter.labelSize(.106f, .12f))
        ModeButton(diameter, stringResource(R.string.classic), false, onClassic)
        ModeButton(diameter, stringResource(R.string.party), true, onParty)
    }
}

@Composable
private fun ModeButton(diameter: Dp, label: String, party: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.size(diameter * (if (party) .74f else .82f), (diameter * .225f).coerceAtLeast(48.dp))
            .clip(CircleShape).background(if (party) mint else charcoal)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(diameter * .04f, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(diameter * .16f)) {
            val d = size.width
            if (party) {
                fun line(x: Float, y: Float, endX: Float, endY: Float) {
                    drawLine(Color.Black, Offset(x * d, y * d), Offset(endX * d, endY * d),
                        d * .085f, StrokeCap.Round)
                }
                line(.08f, .92f, .37f, .31f)
                line(.37f, .31f, .69f, .63f)
                line(.69f, .63f, .08f, .92f)
                line(.24f, .59f, .41f, .76f)
                line(.55f, .18f, .55f, .06f)
                line(.71f, .29f, .83f, .17f)
                line(.82f, .46f, .95f, .46f)
            } else {
                repeat(6) { index ->
                    drawArc(wheelColors[index], index * 60f - 118f, 54f, true)
                }
                drawCircle(charcoal, d * .17f)
                drawCircle(Color.White, d * .11f)
            }
        }
        Text(label, color = if (party) Color.Black else Color.White,
            fontWeight = FontWeight.Black, fontSize = diameter.labelSize(.115f, .135f))
    }
}

@Composable
internal fun CategoryPicker(
    diameter: Dp,
    categories: Map<String, String>,
    level: ChallengeLevel,
    onLevel: (ChallengeLevel) -> Unit,
    onCategory: (String?) -> Unit
) {
    val scroll = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val focus = remember { FocusRequester() }
    LaunchedEffect(focus) { focus.requestFocus() }
    Box(Modifier.size(diameter)) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize()
                .onRotaryScrollEvent { event ->
                    scroll.dispatchRawDelta(event.verticalScrollPixels)
                    true
                }
                .focusRequester(focus).focusable(),
            state = scroll,
            autoCentering = null,
            contentPadding = PaddingValues(top = diameter * .045f, bottom = diameter * .33f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(diameter * .016f)
        ) {
            item {
                Text(stringResource(R.string.level), color = Color.White,
                    fontSize = diameter.labelSize(.1f, .12f), lineHeight = diameter.labelSize(.1f, .12f),
                    fontWeight = FontWeight.Black)
            }
            item {
                LevelSelector(diameter, level, onLevel)
            }
            item {
                CategoryButton(diameter, stringResource(R.string.surprise_me), charcoal, Color.White) {
                    onCategory(null)
                }
            }
            categories.entries.forEachIndexed { index, (id, name) ->
                item(key = id) {
                    CategoryButton(diameter, name, wheelColors[(index + 2) % wheelColors.size], Color.Black) {
                        onCategory(id)
                    }
                }
            }
        }
        PositionIndicator(scalingLazyListState = scroll)
    }
}

@Composable
internal fun levelLabel(level: ChallengeLevel) =
    stringResource(if (level == ChallengeLevel.CASUAL) R.string.casual else R.string.party)

@Composable
private fun LevelSelector(diameter: Dp, level: ChallengeLevel, onLevel: (ChallengeLevel) -> Unit) {
    Row(Modifier.size(diameter * .8f, 48.dp).clip(CircleShape).selectableGroup()) {
        for (option in ChallengeLevel.entries) {
            val active = option == level
            val label = levelLabel(option)
            Box(
                Modifier.weight(1f).fillMaxHeight().background(if (active) mint else charcoal)
                    .selectable(active, role = Role.RadioButton) { onLevel(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(if (active) "✓ $label" else label, color = if (active) Color.Black else Color.White,
                    fontSize = diameter.labelSize(.073f, .085f), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CategoryButton(diameter: Dp, label: String, background: Color, foreground: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(diameter * .8f, 48.dp).clip(CircleShape).background(background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = foreground, fontSize = diameter.labelSize(.085f, .097f),
            fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
