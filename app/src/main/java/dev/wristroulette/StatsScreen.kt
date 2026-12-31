package dev.wristroulette

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text

@Composable
internal fun StatsScreen(
    diameter: Dp, game: SpinState, labels: List<String>, colors: List<Color>, onBack: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = diameter * .14f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(stringResource(R.string.completed_spins, game.completedSpins),
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = diameter.labelSize(.085f, .10f))
        game.round?.let { round ->
            Text(stringResource(R.string.round_stats, round, game.remaining.size),
                color = Color.LightGray, fontSize = diameter.labelSize(.065f, .075f))
        }
        game.selections.forEachIndexed { index, count ->
            Text(stringResource(R.string.player_stats, labels[index], count),
                color = colors[index], fontSize = diameter.labelSize(.075f))
        }
        Button(onClick = onBack, modifier = Modifier.size(diameter * .48f, 48.dp)) {
            Text(stringResource(R.string.back))
        }
    }
}
