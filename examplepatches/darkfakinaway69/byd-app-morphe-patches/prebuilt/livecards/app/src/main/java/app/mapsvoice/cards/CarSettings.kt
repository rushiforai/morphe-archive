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

// The settings of "Car info", for a BYD Destroyer 05 only. [values] comes from the extension's CarInfoSettings: "dark"
// and, when the car is one, "destroyer05" as in CarCard, with the names: "part_ids", "part_names", "part_notes",
// "colour_ids", "colour_names". [action] gets "close", "colour:<id>", "sunroof:<true or false>", "litres:<…>" 
// "show:<part>:<…>" or "move:<part>:<up or down>".

@Composable
internal fun CarSettings(values: Bundle, fonts: Fonts, action: (String) -> Unit) {
    val own = values.getBundle("destroyer05")
    CardTheme(values.getBoolean("dark", true), fonts) {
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
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Car(own, values.getBoolean("dark", true), action, Modifier.weight(0.45f))
                            Parts(own, action, Modifier.weight(0.55f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Car(own, values.getBoolean("dark", true), action, Modifier)
                            Parts(own, action, Modifier)
                        }
                    }
                }
            }
        }
    }
}

/** The car as the card draws it, its colours and its sunroof. */
@Composable
private fun Car(own: Bundle, dark: Boolean, action: (String) -> Unit, modifier: Modifier) = Column(modifier) {
    val colour = own.getString("colour")
    val sunroof = own.getBoolean("sunroof")
    Surface(shape = RoundedCornerShape(OUTER), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Box(Modifier.fillMaxWidth().background(destroyer05Ground(dark)).padding(vertical = 8.dp), Alignment.Center) {
            Destroyer05Drawing(colour, sunroof, dark, null, null, Modifier.height(270.dp).aspectRatio(DESTROYER_05_ASPECT))
        }
    }
    Label("Car colour")
    val names = own.getStringArray("colour_names").orEmpty()
    own.getStringArray("colour_ids").orEmpty().withIndex().chunked(2).forEach { pair ->
        Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((i, id) in pair) Colour(id, names[i], id == colour, Modifier.weight(1f)) { action("colour:$id") }
        }
    }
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

/** What the card shows, a switch for each part, and the fuel's unit under the battery and fuel. */
@Composable
private fun Parts(own: Bundle, action: (String) -> Unit, modifier: Modifier) = Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
    var ordering by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Label(if (ordering) "Order on the card" else "Shown on the card", Modifier.weight(1f))
        TextButton({ ordering = !ordering }) { Text(if (ordering) "Done" else "Change order") }
    }
    val ids = own.getStringArray("part_ids").orEmpty()
    val names = own.getStringArray("part_names").orEmpty()
    val notes = own.getStringArray("part_notes").orEmpty()
    val hidden = own.getStringArray("hidden").orEmpty()
    ids.forEachIndexed { i, id ->
        if (ordering) {
            MoveRow(names[i], i == 0, i == ids.lastIndex) { action("move:$id:$it") }
            return@forEachIndexed
        }
        SwitchRow(names[i], notes[i], id !in hidden, if (i == 0) OUTER else INNER, if (i == ids.lastIndex) OUTER else INNER) {
            action("show:$id:$it")
        }
        if (id == "levels") SwitchRow("Fuel in litres", "With the tank's total. Off: percent", own.getBoolean("litres"), INNER, INNER) {
            action("litres:$it")
        }
    }
}

private val OUTER = 24.dp
private val INNER = 6.dp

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

/** A part while the order is changed: up or down one place. */
@Composable
private fun MoveRow(title: String, first: Boolean, last: Boolean, move: (String) -> Unit) = Surface(
    shape = RoundedCornerShape(if (first) OUTER else INNER, if (first) OUTER else INNER, if (last) OUTER else INNER, if (last) OUTER else INNER),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(start = 20.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        FilledTonalIconButton({ move("up") }, enabled = !first) { Icon(Icons.Up, "Move $title up") }
        Spacer(Modifier.width(8.dp))
        FilledTonalIconButton({ move("down") }, enabled = !last) { Icon(Icons.Down, "Move $title down") }
    }
}

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) = Text(
    text, modifier.padding(start = 8.dp, top = 12.dp, bottom = 8.dp), style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
)
