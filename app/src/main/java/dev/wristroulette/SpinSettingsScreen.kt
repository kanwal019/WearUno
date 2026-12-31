package dev.wristroulette

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.SwitchDefaults
import androidx.wear.compose.material.Text

internal data class SpinSettings(
    val duration: SpinDuration,
    val celebrate: Boolean,
    val ticks: Boolean,
    val winner: Boolean
)

@Composable
internal fun SpinSettingsScreen(
    diameter: Dp,
    settings: SpinSettings,
    onChange: (SpinSettings) -> Unit,
    onBack: () -> Unit
) {
    val mint = wheelColors.first()
    val labelSize = diameter.labelSize(.076f, .094f)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = diameter * .15f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(stringResource(R.string.spin_duration), color = mint,
            fontSize = labelSize, fontWeight = FontWeight.Black)
        for (duration in SpinDuration.entries) {
            val label = when (duration) {
                SpinDuration.QUICK -> R.string.spin_quick
                SpinDuration.STANDARD -> R.string.spin_standard
                SpinDuration.LONG -> R.string.spin_long
            }
            MenuButton(diameter, stringResource(label), duration == settings.duration) {
                onChange(settings.copy(duration = duration))
            }
        }
        FeedbackToggle(diameter, labelSize, stringResource(R.string.celebration), settings.celebrate) {
            onChange(settings.copy(celebrate = it))
        }
        Text(stringResource(R.string.haptics_title), color = mint,
            fontSize = labelSize, fontWeight = FontWeight.Black)
        FeedbackToggle(diameter, labelSize, stringResource(R.string.haptics_spin_ticks), settings.ticks) {
            onChange(settings.copy(ticks = it))
        }
        FeedbackToggle(diameter, labelSize, stringResource(R.string.haptics_winner), settings.winner) {
            onChange(settings.copy(winner = it))
        }
        MenuButton(diameter, stringResource(R.string.back), false, onBack)
    }
}

@Composable
private fun FeedbackToggle(
    diameter: Dp,
    labelSize: TextUnit,
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Box(
        Modifier.size(diameter * .82f, 48.dp)
            .clip(CircleShape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier.fillMaxSize()
                .background(Color(0xff252528), CircleShape)
                .padding(horizontal = diameter * .085f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.White, fontSize = labelSize, fontWeight = FontWeight.Bold)
            Switch(checked = checked, colors = SwitchDefaults.colors(checkedThumbColor = wheelColors.first()))
        }
    }
}
