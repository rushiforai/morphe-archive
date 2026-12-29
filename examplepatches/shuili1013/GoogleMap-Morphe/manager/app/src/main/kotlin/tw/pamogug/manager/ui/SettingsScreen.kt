package tw.pamogug.manager.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.pamogug.core.SpeedingSound
import tw.pamogug.core.VehicleClass
import tw.pamogug.manager.R
import tw.pamogug.manager.points.PointStore
import tw.pamogug.manager.settings.AppearanceStore
import tw.pamogug.manager.settings.SettingsStore
import tw.pamogug.manager.settings.Theme

@Composable
fun SettingsScreen(store: SettingsStore, look: AppearanceStore, points: PointStore, open: (Screen) -> Unit) {
    val settings by store.settings.collectAsStateWithLifecycle()
    val appearance by look.appearance.collectAsStateWithLifecycle()
    val held by points.state.collectAsStateWithLifecycle()
    LaunchedEffect(points) { withContext(Dispatchers.IO) { points.held() } }
    var confirming by rememberSaveable { mutableStateOf(false) }
    var theming by rememberSaveable { mutableStateOf(false) }
    var timing by rememberSaveable { mutableStateOf(false) }
    Page {
        val vehicles = stringResource(R.string.vehicle_title)
        Divided(R.string.vehicle_title) { Info(vehicles, stringResource(R.string.vehicle_more)) }
        Column(Modifier.selectableGroup(), Arrangement.spacedBy(4.dp)) {
            Choice(R.drawable.ic_moto, R.string.vehicle_ordinary, R.string.vehicle_ordinary_note, settings.vehicle == VehicleClass.ORDINARY) {
                store.set(settings.copy(vehicle = VehicleClass.ORDINARY))
            }
            Choice(R.drawable.ic_moto_large, R.string.vehicle_large, R.string.vehicle_large_note, settings.vehicle == VehicleClass.LARGE) {
                if (settings.vehicle != VehicleClass.LARGE) confirming = true
            }
        }

        val alerts = stringResource(R.string.alerts_title)
        Divided(R.string.alerts_title) { Info(alerts, stringResource(R.string.alerts_more)) }
        Alert(
            R.drawable.ic_camera, R.string.cameras_title, R.string.cameras_note, R.string.cameras_more, settings.speedCameras,
            listOf(
                R.string.sample_near to Sample.CAMERA, R.string.sample_too_fast to Sample.TOO_FAST,
                R.string.sample_entered to Sample.ENTERED, R.string.sample_passed to Sample.PASSED,
            ),
        ) { store.set(settings.copy(speedCameras = it)) }
        Alert(
            R.drawable.ic_junction, R.string.enforcement_title, R.string.enforcement_note, R.string.enforcement_more, settings.techEnforcement,
            listOf(R.string.sample_near to Sample.ENFORCEMENT, R.string.sample_passed to Sample.PASSED),
        ) { store.set(settings.copy(techEnforcement = it)) }
        Link(R.drawable.ic_warning, stringResource(R.string.speeding_title), stringResource(settings.speedingSound.label)) { timing = true }
        Note(stringResource(R.string.alerts_note), Modifier.padding(horizontal = 8.dp))
        held?.let {
            val taken = stringResource(if (it.taken) R.string.points_taken else R.string.points_not_taken)
            Note(stringResource(R.string.points_held, it.count, it.reported, it.pending, it.day(), taken), Modifier.padding(horizontal = 8.dp))
        }

        Divided(R.string.look_title)
        Link(R.drawable.ic_theme, stringResource(R.string.theme_title), stringResource(appearance.theme.label)) { theming = true }
        Toggle(R.drawable.ic_palette, R.string.dynamic_title, R.string.dynamic_note, appearance.dynamicColour) { look.set(appearance.copy(dynamicColour = it)) }

        Divided(R.string.advanced_title)
        Link(R.drawable.ic_key, stringResource(R.string.keys_title), stringResource(R.string.keys_entry_note)) { open(Screen.KEYS) }
        Link(R.drawable.ic_info, stringResource(R.string.about_title), stringResource(R.string.about_entry_note)) { open(Screen.ABOUT) }
    }
    if (confirming) Confirm(R.string.large_title, R.string.large_text, R.string.large_confirm, { confirming = false }) {
        store.set(settings.copy(vehicle = VehicleClass.LARGE))
    }
    if (theming) Pick(R.string.theme_title, Theme.entries, appearance.theme, { it.label }, { theming = false }) { look.set(appearance.copy(theme = it)) }
    if (timing) Pick(R.string.speeding_title, SpeedingSound.entries, settings.speedingSound, { it.label }, { timing = false }) {
        store.set(settings.copy(speedingSound = it))
    }
}

/** One of a few, chosen in a dialog that closes with the choice. */
@Composable
private fun <T> Pick(title: Int, all: List<T>, chosen: T, label: (T) -> Int, close: () -> Unit, choose: (T) -> Unit) = AlertDialog(
    onDismissRequest = close,
    title = { Text(stringResource(title)) },
    text = {
        Column(Modifier.selectableGroup().verticalScroll(rememberScrollState())) {
            all.forEach { one ->
                Row(
                    Modifier.fillMaxWidth().clip(ROW).selectable(one == chosen, role = Role.RadioButton) {
                        close()
                        choose(one)
                    }.heightIn(min = 52.dp).padding(horizontal = 8.dp),
                    Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
                ) {
                    RadioButton(one == chosen, null)
                    Text(stringResource(label(one)), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    },
    confirmButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
)

private val SpeedingSound.label
    get() = when (this) {
        SpeedingSound.OFF -> R.string.speeding_off
        SpeedingSound.SECONDS_3 -> R.string.speeding_3
        SpeedingSound.SECONDS_5 -> R.string.speeding_5
        SpeedingSound.SECONDS_10 -> R.string.speeding_10
        SpeedingSound.UNTIL_SLOWER -> R.string.speeding_until_slower
    }

private val Theme.label
    get() = when (this) {
        Theme.SYSTEM -> R.string.theme_system
        Theme.LIGHT -> R.string.theme_light
        Theme.DARK -> R.string.theme_dark
    }

@Composable
private fun Choice(icon: Int, title: Int, note: Int, selected: Boolean, onClick: () -> Unit) = Entry(
    icon, stringResource(title), stringResource(note),
    Modifier.clip(ROW).selectable(selected, role = Role.RadioButton, onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp),
) { RadioButton(selected, null) }

@Composable
private fun Toggle(icon: Int, title: Int, note: Int, on: Boolean, onChange: (Boolean) -> Unit) = Entry(
    icon, stringResource(title), stringResource(note),
    Modifier.clip(ROW).toggleable(on, role = Role.Switch, onValueChange = onChange).padding(horizontal = 8.dp, vertical = 10.dp),
) { Switch(on, null) }

/** A switch with its explanation and its sounds. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Alert(icon: Int, title: Int, note: Int, more: Int, on: Boolean, samples: List<Pair<Int, Sample>>, onChange: (Boolean) -> Unit) = Column {
    val scope = rememberCoroutineScope()
    var playing by remember { mutableStateOf(false) }
    val name = stringResource(title)
    Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Entry(
            icon, name, stringResource(note),
            Modifier.weight(1f).clip(ROW).toggleable(on, role = Role.Switch, onValueChange = onChange).padding(horizontal = 8.dp, vertical = 10.dp),
        )
        Info(name, stringResource(more))
        // The row beside it says the same to a screen reader.
        Switch(on, onChange, Modifier.clearAndSetSemantics {})
    }
    FlowRow(Modifier.padding(start = 48.dp), Arrangement.spacedBy(8.dp)) {
        samples.forEach { (label, sample) ->
            val text = stringResource(label)
            val spoken = stringResource(R.string.sample_spoken, name, text)
            Surface(
                {
                    playing = true
                    scope.launch {
                        try {
                            sample.play()
                        } finally {
                            playing = false
                        }
                    }
                },
                // The padding only shows with large text, where rows would touch.
                Modifier.minimumInteractiveComponentSize().padding(vertical = 3.dp).semantics { contentDescription = spoken }, !playing, CircleShape,
                MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.primary,
            ) {
                Row(Modifier.padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 6.dp).clearAndSetSemantics {}, Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_play), null, Modifier.size(16.dp))
                    Text(text, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
