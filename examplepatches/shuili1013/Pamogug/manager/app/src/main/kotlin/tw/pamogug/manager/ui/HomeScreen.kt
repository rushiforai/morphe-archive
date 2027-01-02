package tw.pamogug.manager.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tw.pamogug.core.PatchState
import tw.pamogug.manager.Pages
import tw.pamogug.manager.R
import tw.pamogug.manager.flow.FlowState
import tw.pamogug.manager.flow.InstallStep
import tw.pamogug.manager.flow.PatchFlow
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.install.AppRecord
import tw.pamogug.manager.install.Installer
import tw.pamogug.manager.microg.MicrogFlow
import tw.pamogug.manager.microg.needed
import tw.pamogug.manager.update.UpdateFlow
import tw.pamogug.manager.update.UpdateStep

@Composable
fun HomeScreen(flow: PatchFlow, microg: MicrogFlow, update: UpdateFlow, installer: Installer, open: (Screen) -> Unit) {
    val state by flow.state.collectAsStateWithLifecycle()
    val run by flow.run.collectAsStateWithLifecycle()
    val microgState by microg.state.collectAsStateWithLifecycle()
    val updateStep by update.step.collectAsStateWithLifecycle()
    Page {
        Head(Modifier.padding(top = 16.dp, bottom = 16.dp)) {
            SourceLink()
            UpdateButton(update, updateStep)
        }
        if (remindsToPatch(state, run)) Block { StatusLine(Status.WARNING, stringResource(R.string.outdated_title), note = stringResource(R.string.outdated_text)) }
        Main(state, run, open)
        if (updateStep != UpdateStep.Idle) UpdateBlock(updateStep)
        state.installed?.let { InstalledMaps(it, state, open) }
        Block(8) { Link(R.drawable.ic_map, stringResource(R.string.map_title), stringResource(R.string.map_why)) { open(Screen.MAP) } }
        if (microgState.present?.needed == true) Block {
            Entry(R.drawable.ic_account, stringResource(R.string.microg_title), stringResource(R.string.microg_why))
            MicrogActions(microg, microgState, installer, compact = true)
        }
    }
}

/** Not while it is being patched again or waits to be installed: the main button leads on to that. */
private fun remindsToPatch(state: FlowState, run: PatchState) =
    state.outdated && run !is PatchState.Running && !state.starting && (state.output == null || state.install == InstallStep.Installed)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Head(modifier: Modifier, links: @Composable () -> Unit) {
    // On its side a phone has no height to spare: the main button must be in sight.
    if (LocalWindowInfo.current.containerDpSize.height < 480.dp) Row(
        modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
    ) {
        Logo(48.dp)
        Column(Modifier.weight(1f)) { Name(TextAlign.Start) }
        Column { links() }
    } else Column(modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
        Logo(112.dp)
        Spacer(Modifier.size(4.dp))
        Name(TextAlign.Center)
        // Below each other with large text.
        FlowRow(horizontalArrangement = Arrangement.Center) { links() }
    }
}

/** The drawing leaves the margin a launcher icon needs, hence the scale. */
@Composable
private fun Logo(size: Dp) =
    Icon(painterResource(R.drawable.ic_logo), null, Modifier.size(size).scale(1.6f), tint = MaterialTheme.colorScheme.primary)

@Composable
private fun Name(align: TextAlign) {
    Text(
        stringResource(R.string.app_name), Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, textAlign = align,
    )
    Text(
        stringResource(R.string.home_about),
        style = MaterialTheme.typography.bodyLarge.copy(lineBreak = LineBreak.Heading), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = align,
    )
}

@Composable
private fun SourceLink() {
    val context = LocalContext.current
    SmallButton(R.drawable.ic_code, "GitHub") { context.openPage(Pages.SOURCE) }
}

@Composable
fun SmallButton(@DrawableRes icon: Int, label: String, enabled: Boolean = true, onClick: () -> Unit) = TextButton(onClick, enabled = enabled) {
    Icon(painterResource(icon), null, Modifier.size(20.dp))
    Spacer(Modifier.size(8.dp))
    Text(label)
}

@Composable
private fun ColumnScope.Main(state: FlowState, run: PatchState, open: (Screen) -> Unit) {
    val installed = state.installed
    val newer = installed != null && state.supported.any { it.versionCode > installed.versionCode }
    val (icon, label, screen) = when {
        run is PatchState.Running || state.starting -> Triple(R.drawable.ic_next, R.string.home_running, Screen.RUN)
        run is PatchState.Failed -> Triple(R.drawable.ic_warning, R.string.home_failed, Screen.RUN)
        state.output != null && state.install != InstallStep.Installed -> Triple(R.drawable.ic_patch, R.string.home_continue, Screen.RUN)
        installed == null -> Triple(R.drawable.ic_patch, R.string.home_install, Screen.FILE)
        newer -> Triple(R.drawable.ic_patch, R.string.home_update, Screen.FILE)
        else -> Triple(R.drawable.ic_refresh, R.string.patch_again, Screen.FILE)
    }
    MainButton(icon, stringResource(label)) { open(screen) }
    if (installed == null) state.supported.firstOrNull()?.let {
        Text(
            stringResource(R.string.home_supported, it.versionName), Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun InstalledMaps(app: AppRecord, state: FlowState, open: (Screen) -> Unit) {
    val context = LocalContext.current
    val icon by produceState<ImageBitmap?>(null, app) {
        value = withContext(Dispatchers.IO) { runCatching { context.packageManager.getApplicationIcon(app.packageName).toBitmap(144, 144).asImageBitmap() }.getOrNull() }
    }
    Block {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            icon?.let { Image(it, null, Modifier.size(48.dp).clip(CircleShape)) } ?: CircularProgressIndicator(Modifier.size(48.dp))
            Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.maps_name), style = MaterialTheme.typography.titleMedium)
                Note(app.versionName)
            }
        }
        val source = state.source
        when {
            !app.enabled -> StatusLine(Status.PROBLEM, stringResource(R.string.home_disabled))
            source == null -> StatusLine(Status.UNKNOWN, stringResource(R.string.source_unknown))
            source.acceptedByAndroidAuto -> StatusLine(Status.OK, stringResource(R.string.source_accepted))
            else -> StatusLine(
                Status.PROBLEM, stringResource(R.string.source_rejected),
                stringResource(if (state.sourceIgnored) R.string.source_ignored_more else R.string.source_rejected_more),
            )
        }
        Actions(
            Action(R.drawable.ic_settings, stringResource(R.string.settings_title)) { open(Screen.SETTINGS) },
            Action(R.drawable.ic_info, stringResource(R.string.app_info)) { context.openAppInfo(app.packageName) },
            Action(R.drawable.ic_open, stringResource(R.string.app_open)) {
                context.packageManager.getLaunchIntentForPackage(app.packageName)?.let { context.open(it) } ?: context.toast(R.string.open_failed)
            },
        )
    }
}
