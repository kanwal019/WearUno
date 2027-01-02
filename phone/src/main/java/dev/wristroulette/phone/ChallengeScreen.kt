package dev.wristroulette.phone

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.wristroulette.ChallengeTurn

@Composable
internal fun ChallengeScreen(
    turn: ChallengeTurn, categories: Map<String, String>, onSkip: () -> Unit, onDone: () -> Unit
) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)) {
            Text(stringResource(R.string.winner, turn.player), color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(categories.getValue(turn.challenge.categoryId), style = MaterialTheme.typography.titleMedium)
            Text(turn.challenge.text, style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onSkip, modifier = Modifier.weight(1f).height(56.dp)) {
                Text(stringResource(R.string.skip))
            }
            Button(onClick = onDone, modifier = Modifier.weight(1f).height(56.dp)) {
                Text(stringResource(R.string.done))
            }
        }
    }
}
