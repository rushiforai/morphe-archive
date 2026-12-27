package com.turboready.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TR.Card),
        border = BorderStroke(1.dp, TR.Line),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 14.dp, height = 2.dp).background(TR.Red))
                Spacer(Modifier.width(10.dp))
                Text(title.uppercase(), style = MaterialTheme.typography.titleMedium, color = TR.Text2)
            }
            content()
        }
    }
}

@Composable
fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = TR.Text3)
}

@Composable
fun SubHeader(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = TR.White,
        modifier = Modifier.padding(top = 4.dp))
}

@Composable
fun switchColors() = SwitchDefaults.colors(
    checkedThumbColor = TR.White,
    checkedTrackColor = TR.Red,
    checkedBorderColor = TR.Red,
    uncheckedThumbColor = TR.Text2,
    uncheckedTrackColor = TR.Black,
    uncheckedBorderColor = TR.Line,
)

@Composable
fun radioColors() = RadioButtonDefaults.colors(selectedColor = TR.Red, unselectedColor = TR.Text3)

@Composable
fun SwitchRow(label: String, checked: Boolean, desc: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (desc != null) Hint(desc)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange, colors = switchColors())
    }
}

@Composable
fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick = onClick, colors = radioColors())
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun IntSlider(label: String, value: Int, range: IntRange, step: Int = 1, unit: String = "", onCommit: (Int) -> Unit) {
    var local by remember(value) { mutableFloatStateOf(value.toFloat()) }
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = TR.Text2)
            Text("${local.roundToInt()}$unit", fontWeight = FontWeight.Medium, color = TR.White)
        }
        Slider(
            value = local,
            onValueChange = { local = (range.first + ((it - range.first) / step).roundToInt() * step).toFloat() },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = ((range.last - range.first) / step - 1).coerceAtLeast(0),
            onValueChangeFinished = { onCommit(local.roundToInt()) },
            colors = SliderDefaults.colors(
                thumbColor = TR.White,
                activeTrackColor = TR.Red,
                inactiveTrackColor = TR.Line,
                activeTickColor = TR.Red,
                inactiveTickColor = TR.Line,
            ),
            modifier = Modifier.height(32.dp),
        )
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = TR.Red,
    unfocusedBorderColor = TR.Line,
    focusedLabelColor = TR.Red,
    unfocusedLabelColor = TR.Text2,
    cursorColor = TR.Red,
    focusedContainerColor = TR.Black,
    unfocusedContainerColor = TR.Black,
)

/** Text field with local state (no cursor jumps); every change is saved immediately. */
@Composable
fun PrefTextField(
    label: String,
    value: String,
    placeholder: String = "",
    supporting: String? = null,
    isError: Boolean = false,
    mono: Boolean = true,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onChange: (String) -> Unit,
) {
    var text by remember { mutableStateOf(value) }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it; onChange(it) },
        label = { Text(label) },
        placeholder = { if (placeholder.isNotEmpty()) Text(placeholder, color = TR.Text3) },
        singleLine = true,
        isError = isError,
        supportingText = supporting?.let { { Text(it) } },
        textStyle = if (mono) TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp) else MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(10.dp),
        colors = fieldColors(),
        modifier = modifier,
    )
}

@Composable
fun PrimaryButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TR.Red, contentColor = TR.White,
            disabledContainerColor = TR.Line, disabledContentColor = TR.Text3),
    ) { Text(text.uppercase(), style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun GhostButton(text: String, enabled: Boolean = true, mono: Boolean = false, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (enabled) TR.Line else TR.Line.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TR.White, disabledContentColor = TR.Text3),
    ) {
        if (mono) Text(text, fontFamily = FontFamily.Monospace)
        else Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
