package dev.wristroulette

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Text

@Composable
internal fun AppearanceScreen(
    diameter: Dp, appearance: Appearance, count: Int,
    onTheme: (WheelTheme) -> Unit, onEdit: (Int) -> Unit
) {
    val labels = playerLabels(count, appearance.initials)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = diameter * .15f),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (theme in WheelTheme.entries) {
            val active = theme == appearance.theme
            Button(onClick = { onTheme(theme) }, modifier = Modifier.size(diameter * .74f, 48.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (active) theme.colors.first() else Color(0xff252528),
                    contentColor = if (active) Color.Black else Color.White
                )) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(theme.label), fontSize = diameter.labelSize(.072f, .082f),
                        fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        theme.colors.forEach { color ->
                            Box(Modifier.size(8.dp).background(color, CircleShape))
                        }
                    }
                }
            }
        }
        Text(stringResource(R.string.initials), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.initials_fallback), modifier = Modifier.width(diameter * .78f),
            textAlign = TextAlign.Center, fontSize = diameter.labelSize(.065f))
        labels.forEachIndexed { index, label ->
            Button(onClick = { onEdit(index) }, modifier = Modifier.size(diameter * .74f, 48.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = appearance.theme.colors[index])) {
                Text(stringResource(R.string.edit_initials, index + 1, label), color = Color.Black,
                    fontSize = diameter.labelSize(.07f, .082f), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun InitialsEditor(diameter: Dp, index: Int, initial: String, onDone: (String) -> Unit) {
    var value by rememberSaveable(index) { mutableStateOf(initial) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.wheel_winner, index + 1), fontWeight = FontWeight.Bold)
        BasicTextField(value, onValueChange = { value = it.filter(Char::isLetter).uppercase().take(2) },
            modifier = Modifier.size(diameter * .65f, 48.dp).background(Color(0xff252528), CircleShape),
            singleLine = true, cursorBrush = SolidColor(Color.White),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            textStyle = TextStyle(color = Color.White, textAlign = TextAlign.Center,
                fontSize = diameter.labelSize(.12f, .14f)),
            decorationBox = { inner ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) Text(stringResource(R.string.initials_hint),
                        fontSize = diameter.labelSize(.065f, .075f), color = Color.LightGray)
                    inner()
                }
            })
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { onDone("") }, modifier = Modifier.size(diameter * .34f, 48.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xff252528))) {
                Text(stringResource(R.string.clear_initials), color = Color.White,
                    fontSize = diameter.labelSize(.067f, .078f))
            }
            Button(onClick = { onDone(value) }, modifier = Modifier.size(diameter * .34f, 48.dp)) {
                Text(stringResource(R.string.ok))
            }
        }
    }
}
