package dev.wristroulette

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Text

@Composable
internal fun ChallengeScreen(
    diameter: Dp, turn: ChallengeTurn, category: String, label: String, color: Color,
    onSkip: () -> Unit, onDone: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(top = diameter * .10f, bottom = diameter * .11f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.named_winner, label), color = color,
            fontWeight = FontWeight.Bold, fontSize = diameter.labelSize(.068f, .084f))
        Text(category, color = Color.White, fontWeight = FontWeight.Bold,
            fontSize = diameter.labelSize(.064f, .078f))
        key(turn.challenge.id) {
            Box(Modifier.weight(1f).width(diameter * .80f), contentAlignment = Alignment.Center) {
                Text(turn.challenge.text,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    color = Color.White, textAlign = TextAlign.Center,
                    fontSize = diameter.labelSize(.078f, .083f),
                    lineHeight = diameter.labelSize(.092f, .095f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ChallengeAction(stringResource(R.string.challenge_skip), Color.DarkGray, Color.White, onSkip)
            ChallengeAction(stringResource(R.string.challenge_done), wheelColors.first(), Color.Black, onDone)
        }
    }
}

@Composable
private fun ChallengeAction(label: String, background: Color, foreground: Color, onClick: () -> Unit) {
    Box(Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).clip(CircleShape)
        .background(background).clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
        Text(label, color = foreground, fontWeight = FontWeight.Bold)
    }
}
