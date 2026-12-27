package dev.wristroulette

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.SwitchDefaults
import androidx.wear.compose.material.Text

internal data class HapticSettings(val ticks: Boolean, val winner: Boolean)

@Composable
internal fun HapticsScreen(
    diameter: Dp,
    settings: HapticSettings,
    onChange: (HapticSettings) -> Unit,
    onBack: () -> Unit
) {
    val mint = wheelColors.first()
    val labelSize = with(LocalDensity.current) { (diameter * .076f).toSp() }
    Column(
        Modifier.size(diameter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.height(diameter * .21f), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.haptics_title), color = mint,
                fontSize = labelSize, fontWeight = FontWeight.Black)
        }
        HapticToggle(diameter, labelSize, stringResource(R.string.haptics_spin_ticks), settings.ticks) {
            onChange(settings.copy(ticks = it))
        }
        HapticToggle(diameter, labelSize, stringResource(R.string.haptics_winner), settings.winner) {
            onChange(settings.copy(winner = it))
        }
        Box(
            Modifier.size(diameter * .44f, diameter * .24f)
                .clip(CircleShape).background(mint)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.back), color = Color.Black,
                fontSize = labelSize, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HapticToggle(
    diameter: Dp,
    labelSize: TextUnit,
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Box(
        Modifier.size(diameter * .82f, diameter * .25f)
            .clip(CircleShape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier.fillMaxWidth().height(diameter * .219f)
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
