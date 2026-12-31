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
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Text

@Composable
internal fun RulesScreen(
    diameter: Dp, selected: RoundRule, onStats: () -> Unit,
    onSelect: (RoundRule) -> Unit, onRestart: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(vertical = diameter * .15f), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (rule in RoundRule.entries) {
            val label = when (rule) {
                RoundRule.INDEPENDENT -> R.string.independent
                RoundRule.ELIMINATION -> R.string.elimination
                RoundRule.NO_REPEAT -> R.string.no_repeat
            }
            RuleButton(diameter, stringResource(label), selected == rule) { onSelect(rule) }
        }
        RuleButton(diameter, stringResource(R.string.statistics), false, onStats)
        RuleButton(diameter, stringResource(R.string.restart), false, onRestart)
    }
}

@Composable
private fun RuleButton(diameter: Dp, label: String, active: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.size(diameter * .76f, 48.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = if (active) wheelColors.first() else Color(0xff252528),
            contentColor = if (active) Color.Black else Color.White
        )) {
        Text(label, fontSize = diameter.labelSize(.075f, .085f), fontWeight = FontWeight.Bold)
    }
}
