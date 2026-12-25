package app.mapsvoice.cards

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The settings of "Car info", for a BYD Destroyer 05 only: car colour and sunroof. [values] comes from the extension's
// CarInfoSettings: "dark" and, when the car is one, "destroyer05" with "colour", "sunroof", "trim", "colour_ids",
// and "colour_names". [action] gets "close", "colour:<id>", or "sunroof:<true or false>".

@Composable
internal fun CarSettings(values: Bundle, fonts: Fonts, action: (String) -> Unit) {
    val own = values.getBundle("destroyer05")
    CardTheme(values.getBoolean("dark", true), fonts, values.getString("theme")) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(Modifier.fillMaxWidth().heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.9f).dp)) {
                Row(Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton({ action("close") }) { Icon(Icons.Back, "Back") }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Car info", style = MaterialTheme.typography.titleLarge)
                        if (own != null) Text(listOfNotNull("BYD Destroyer 05", own.getString("trim")).joinToString(" "), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                BoxWithConstraints(Modifier.verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
                    if (own == null) {
                        Text(
                            "These settings are for the BYD Destroyer 05. Install and open BYD Destroyer Services to see them.",
                            Modifier.padding(vertical = 24.dp), style = MaterialTheme.typography.bodyLarge,
                        )
                    } else if (maxWidth >= 660.dp) {
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.Top) {
                            CarPreview(own, values.getBoolean("dark", true), Modifier.weight(0.45f))
                            CarOptions(own, action, Modifier.weight(0.55f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CarPreview(own, values.getBoolean("dark", true), Modifier.fillMaxWidth())
                            CarOptions(own, action, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

/** The car as the card draws it. */
@Composable
private fun CarPreview(own: Bundle, dark: Boolean, modifier: Modifier) =
    Surface(modifier, shape = RoundedCornerShape(OUTER), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Box(Modifier.fillMaxWidth().background(destroyer05Ground(dark)).padding(vertical = 16.dp), Alignment.Center) {
            Destroyer05Drawing(own.getString("colour"), own.getBoolean("sunroof"), dark, null, null, Modifier.height(270.dp).aspectRatio(DESTROYER_05_ASPECT))
        }
    }

/** Car colour and sunroof options. */
@Composable
private fun CarOptions(own: Bundle, action: (String) -> Unit, modifier: Modifier) = Column(modifier) {
    val colour = own.getString("colour")
    val sunroof = own.getBoolean("sunroof")
    Label("Car colour")
    val names = own.getStringArray("colour_names").orEmpty()
    own.getStringArray("colour_ids").orEmpty().withIndex().chunked(2).forEach { pair ->
        Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((i, id) in pair) Colour(id, names[i], id == colour, Modifier.weight(1f)) { action("colour:$id") }
        }
    }
    Spacer(Modifier.height(4.dp))
    SwitchRow("Sunroof", "On the drawing of the car. Follows your trim until you change it", sunroof, OUTER, OUTER) { action("sunroof:$it") }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Colour(id: String, name: String, chosen: Boolean, modifier: Modifier, choose: () -> Unit) = ToggleButton(
    chosen, { choose() }, modifier.height(56.dp), contentPadding = PaddingValues(horizontal = 12.dp),
    colors = ToggleButtonDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface,
    ),
) {
    Box(Modifier.size(28.dp).clip(CircleShape).background(destroyer05Sample(id)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape))
    Spacer(Modifier.width(10.dp))
    Text(name, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

private val OUTER = 24.dp

/** A row with a switch: the whole row is one touch target. [top] and [bottom]: its corners, rounder at a group's ends. */
@Composable
private fun SwitchRow(title: String, note: String, on: Boolean, top: Dp, bottom: Dp, change: (Boolean) -> Unit) =
    Surface(shape = RoundedCornerShape(top, top, bottom, bottom), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(
            Modifier.fillMaxWidth().toggleable(on, role = Role.Switch, onValueChange = change).heightIn(min = 72.dp)
                .padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 16.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(on, null, thumbContent = { Icon(if (on) Icons.Check else Icons.Close, null, Modifier.size(SwitchDefaults.IconSize)) })
        }
    }

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) = Text(
    text, modifier.padding(start = 8.dp, top = 12.dp, bottom = 8.dp), style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
)
