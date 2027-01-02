package dev.wristroulette.phone

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.wristroulette.ChallengeLevel
import dev.wristroulette.PartySelection
import dev.wristroulette.RoundRule
import dev.wristroulette.SpinState
import dev.wristroulette.playerRange
import dev.wristroulette.previewCount

@Composable
internal fun SetupScreen(
    game: SpinState, party: Boolean, selection: PartySelection, categories: Map<String, String>,
    onCount: (Int) -> Unit, onParty: (Boolean) -> Unit, onRule: (RoundRule) -> Unit,
    onSelection: (PartySelection) -> Unit, onStart: () -> Unit
) {
    val remove = stringResource(R.string.remove_player)
    val add = stringResource(R.string.add_player)
    Column(Modifier.widthIn(max = 560.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label(R.string.players)
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = { onCount(previewCount(game.count, -1)) },
                    modifier = Modifier.semantics { contentDescription = remove },
                    enabled = game.count > playerRange.first) { Text("−") }
                Text(game.count.toString(), Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { onCount(previewCount(game.count, 1)) },
                    modifier = Modifier.semantics { contentDescription = add },
                    enabled = game.count < playerRange.last) { Text("+") }
            }
            Label(R.string.mode)
            ChoiceRow(listOf(R.string.classic, R.string.party), if (party) 1 else 0) { onParty(it == 1) }
            Label(R.string.rules)
            for (rule in RoundRule.entries) {
                val label = when (rule) {
                    RoundRule.INDEPENDENT -> R.string.independent
                    RoundRule.ELIMINATION -> R.string.elimination
                    RoundRule.NO_REPEAT -> R.string.no_repeat
                }
                FilterChip(selected = game.rule == rule, onClick = { onRule(rule) },
                    label = { Text(stringResource(label)) }, modifier = Modifier.fillMaxWidth())
            }
            if (party) {
                Label(R.string.level)
                ChoiceRow(listOf(R.string.casual, R.string.party), selection.level.ordinal) {
                    onSelection(selection.copy(level = ChallengeLevel.entries[it]))
                }
                Label(R.string.category)
                CategoryMenu(categories, selection.categoryId) { onSelection(selection.copy(categoryId = it)) }
            }
        }
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(56.dp)) {
            Text(stringResource(R.string.start), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Label(id: Int) {
    Text(stringResource(id), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun ChoiceRow(labels: List<Int>, selected: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        labels.forEachIndexed { index, label ->
            FilterChip(selected = index == selected, onClick = { onChange(index) },
                label = { Text(stringResource(label)) }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun CategoryMenu(categories: Map<String, String>, selected: String?, onSelect: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val surprise = stringResource(R.string.surprise)
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(categories[selected] ?: surprise)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(surprise) }, onClick = { onSelect(null); expanded = false })
            categories.forEach { (id, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { onSelect(id); expanded = false })
            }
        }
    }
}
