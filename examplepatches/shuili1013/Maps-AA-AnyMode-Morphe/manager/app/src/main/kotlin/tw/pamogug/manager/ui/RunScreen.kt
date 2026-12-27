package tw.pamogug.manager.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import tw.pamogug.core.Packages
import tw.pamogug.core.PatchState
import tw.pamogug.core.PatchStep
import tw.pamogug.manager.R
import tw.pamogug.manager.flow.FlowState
import tw.pamogug.manager.flow.GroupProgress
import tw.pamogug.manager.flow.GroupState
import tw.pamogug.manager.flow.InstallStep
import tw.pamogug.manager.flow.PatchFlow
import tw.pamogug.manager.flow.RunGroup
import tw.pamogug.manager.flow.RunTimeline
import tw.pamogug.manager.flow.SaveStep
import tw.pamogug.manager.flow.groupsOf
import tw.pamogug.manager.flow.overall
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.install.InstallConflict
import tw.pamogug.manager.install.Installer

/** A run from its start to the installed and checked Maps. What to do next is always at the top. */
@Composable
fun RunScreen(flow: PatchFlow, installer: Installer, open: (Screen) -> Unit) {
    val state by flow.state.collectAsStateWithLifecycle()
    val run by flow.run.collectAsStateWithLifecycle()
    val running = run is PatchState.Running || state.starting
    val told by produceState(RunTimeline() to 0.0, running, run is PatchState.Failed) {
        do {
            value = withContext(Dispatchers.IO) { flow.timeline() }
            delay(300)
        } while (running)
    }
    val groups = groupsOf(state, run, told.first, told.second)
    val part by animateFloatAsState(overall(groups, run), label = "overall")
    val again = rememberStart(flow)
    val context = LocalContext.current
    Column {
        Progress(part, Modifier.fillMaxWidth().height(4.dp))
        Page {
            when (val now = run) {
                is PatchState.Running -> {}
                else -> when {
                    state.starting -> {}
                    state.output != null -> Result(flow, state, installer, again, open)
                    now is PatchState.Failed -> Block {
                        // The runner's message is already in the user's language.
                        StatusLine(Status.PROBLEM, now.message)
                        Actions(
                            Action(R.drawable.ic_refresh, stringResource(R.string.retry), state.patchable, again),
                            Action(R.drawable.ic_file, stringResource(R.string.file_change)) { open(Screen.FILE) },
                            Action(R.drawable.ic_share, stringResource(R.string.log_share)) { context.shareLog(flow.log) },
                        )
                    }
                    state.bundleDamaged -> StatusLine(Status.PROBLEM, stringResource(R.string.patch_bundle_damaged))
                    else -> {
                        Note(stringResource(R.string.run_none))
                        MainButton(R.drawable.ic_patch, stringResource(R.string.patch_start), state.patchable, again)
                    }
                }
            }
            groups.forEach { Group(it, state, run, told.first) }
            if (running) OtherButton(R.string.cancel, run is PatchState.Running) { flow.cancel() }
        }
    }
}

private val RunGroup.title
    get() = when (this) {
        RunGroup.PREPARE -> R.string.group_prepare
        RunGroup.MERGE -> R.string.group_merge
        RunGroup.PATCH -> R.string.group_patch
        RunGroup.SIGN -> R.string.group_sign
        RunGroup.INSTALL -> R.string.group_install
        RunGroup.CHECK -> R.string.group_check
    }

@Composable
private fun GroupState.text() = stringResource(
    when (this) {
        GroupState.WAITING -> R.string.state_waiting
        GroupState.RUNNING -> R.string.state_running
        GroupState.DONE -> R.string.state_done
        GroupState.WARNING -> R.string.status_warning
        GroupState.FAILED -> R.string.status_problem
    },
)

@Composable
private fun Group(progress: GroupProgress, state: FlowState, run: PatchState, timeline: RunTimeline) {
    val (group, now, seconds) = progress
    // The one at work is open by itself; the others open on a tap, as far as they have parts.
    var opened by rememberSaveable { mutableStateOf(false) }
    val parts = when (group) {
        RunGroup.PATCH -> state.patches.map { name ->
            name to when {
                now == GroupState.DONE || name in timeline.applied -> GroupState.DONE
                run is PatchState.Running && run.patch == name -> GroupState.RUNNING
                else -> GroupState.WAITING
            }
        }
        RunGroup.SIGN -> listOf(PatchStep.WRITING to R.string.run_writing, PatchStep.SIGNING to R.string.run_signing).map { (step, text) ->
            stringResource(text) to when {
                now == GroupState.DONE || now == GroupState.RUNNING && (run as? PatchState.Running)?.step?.let { it > step } == true -> GroupState.DONE
                (run as? PatchState.Running)?.step == step -> GroupState.RUNNING
                else -> GroupState.WAITING
            }
        }
        else -> emptyList()
    }
    val expandable = parts.isNotEmpty() && now != GroupState.WAITING
    val expanded = expandable && (now == GroupState.RUNNING || now == GroupState.FAILED || opened)
    val spoken = now.text()
    Block(onClick = if (expandable && now == GroupState.DONE) ({ opened = !opened }) else null) {
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                stateDescription = spoken
                if (now == GroupState.RUNNING) liveRegion = LiveRegionMode.Polite
            },
            Arrangement.spacedBy(14.dp), Alignment.CenterVertically,
        ) {
            StateIcon(now)
            Text(
                stringResource(group.title), Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium,
                color = if (now == GroupState.WAITING) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            if (group == RunGroup.PATCH && now == GroupState.RUNNING && state.patches.isNotEmpty())
                Small(stringResource(R.string.patch_count, timeline.applied.size, state.patches.size))
            // Changing all the time, it would only disturb a screen reader.
            if (seconds != null) Small(stringResource(R.string.seconds, seconds))
            if (expandable && now == GroupState.DONE)
                Icon(painterResource(if (expanded) R.drawable.ic_collapse else R.drawable.ic_expand), null, Modifier.size(18.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(start = 6.dp), Arrangement.spacedBy(10.dp)) {
                parts.forEach { (name, part) ->
                    val said = part.text()
                    Row(
                        Modifier.semantics(mergeDescendants = true) { stateDescription = said },
                        Arrangement.spacedBy(14.dp), Alignment.CenterVertically,
                    ) {
                        StateIcon(part, 16)
                        Text(
                            name, style = MaterialTheme.typography.bodyMedium,
                            color = if (part == GroupState.WAITING) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Small(text: String) = Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun StateIcon(state: GroupState, size: Int = 24) = when (state) {
    GroupState.RUNNING -> CircularProgressIndicator(Modifier.size(size.dp).padding(1.dp), strokeWidth = if (size > 20) 2.5.dp else 2.dp)
    GroupState.WAITING -> Icon(painterResource(R.drawable.ic_waiting), null, Modifier.size(size.dp), MaterialTheme.colorScheme.outline)
    GroupState.DONE -> Icon(painterResource(R.drawable.ic_ok), null, Modifier.size(size.dp), Status.OK.color())
    GroupState.WARNING -> Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(size.dp), Status.WARNING.color())
    GroupState.FAILED -> Icon(painterResource(R.drawable.ic_problem), null, Modifier.size(size.dp), Status.PROBLEM.color())
}

/** The finished APK: install it, keep it, or start over. */
@Composable
private fun ColumnScope.Result(flow: PatchFlow, state: FlowState, installer: Installer, again: () -> Unit, open: (Screen) -> Unit) = Block {
    val context = LocalContext.current
    var allowing by rememberSaveable { mutableStateOf(false) }
    var uninstalling by rememberSaveable { mutableStateOf(false) }
    val component = remember { installer.systemInstaller() }
    val result = rememberLauncherForActivityResult(StartActivityForResult()) {
        val code = it.data?.getIntExtra(Installer.EXTRA_INSTALL_RESULT, 0)?.takeIf { code -> code != 0 && it.resultCode != Activity.RESULT_OK }
        flow.installReturned(code)
    }
    val install = {
        val apk = state.output
        if (apk != null && component != null) {
            flow.installStarting()
            try {
                result.launch(installer.installIntent(installer.uriOf(apk), component))
            } catch (e: ActivityNotFoundException) {
                flow.installReturned(null)
            }
        }
    }
    // Android gives no result for this setting, so it is read when the user comes back.
    val permission = rememberLauncherForActivityResult(StartActivityForResult()) { if (installer.allowed()) install() }
    val create = rememberLauncherForActivityResult(CreateDocument(Installer.APK_TYPE)) { uri ->
        if (uri != null) flow.save { context.contentResolver.openOutputStream(uri, "wt") }
    }

    when (val step = state.install) {
        InstallStep.None -> StatusLine(Status.OK, stringResource(R.string.patch_done))
        InstallStep.Waiting -> StatusLine(Status.UNKNOWN, stringResource(R.string.install_waiting))
        is InstallStep.NotInstalled -> StatusLine(
            Status.WARNING, step.code?.let { stringResource(R.string.install_failed, it) } ?: stringResource(R.string.install_cancelled),
        )
        InstallStep.Installed -> {
            val source = state.source
            val names = source?.let { stringResource(R.string.source_detail, it.initiating ?: "—", it.installing ?: "—") }.orEmpty()
            when {
                source == null -> StatusLine(Status.UNKNOWN, stringResource(R.string.source_unknown))
                source.acceptedByAndroidAuto -> {
                    StatusLine(Status.OK, stringResource(R.string.source_accepted), names)
                    StatusLine(Status.WARNING, stringResource(R.string.install_reconnect))
                }
                else -> StatusLine(
                    Status.PROBLEM, stringResource(R.string.source_rejected),
                    stringResource(if (state.sourceIgnored) R.string.source_ignored_more else R.string.source_rejected_more) + "\n\n" + names,
                )
            }
        }
    }
    when {
        component == null -> StatusLine(Status.PROBLEM, stringResource(R.string.install_no_installer))
        state.conflict != null -> {
            val signature = state.conflict == InstallConflict.SIGNATURE
            StatusLine(
                Status.PROBLEM, stringResource(if (signature) R.string.conflict_signature else R.string.conflict_downgrade),
                stringResource(if (signature) R.string.conflict_signature_more else R.string.conflict_downgrade_more),
            )
            if (signature) OtherButton(R.string.conflict_import) { open(Screen.KEYS) }
            OtherButton(R.string.uninstall) { uninstalling = true }
        }
        else -> {
            if (component.packageName != Packages.GOOGLE_PACKAGE_INSTALLER)
                StatusLine(Status.WARNING, stringResource(R.string.install_other_installer), stringResource(R.string.install_other_installer_more, component.packageName))
            val label = stringResource(if (state.install == InstallStep.Installed) R.string.install_again else R.string.install_start)
            val start = { if (installer.allowed()) install() else allowing = true }
            if (state.install == InstallStep.Installed) OtherButton(label, onClick = start) else MainButton(R.drawable.ic_patch, label, onClick = start)
        }
    }
    Actions(
        Action(R.drawable.ic_save, stringResource(R.string.save_apk), state.save != SaveStep.RUNNING) { create.launch("maps-patched.apk") },
        Action(R.drawable.ic_share, stringResource(R.string.log_share)) { context.shareLog(flow.log) },
        Action(R.drawable.ic_refresh, stringResource(R.string.patch_again), state.patchable, again),
    )
    when (state.save) {
        null -> {}
        SaveStep.RUNNING -> Progress(null)
        SaveStep.DONE -> StatusLine(Status.OK, stringResource(R.string.save_done))
        SaveStep.FAILED -> StatusLine(Status.PROBLEM, stringResource(R.string.save_failed))
    }

    if (allowing) Confirm(R.string.allow_title, R.string.allow_text, R.string.allow_open, { allowing = false }) {
        try {
            permission.launch(installer.allowIntent())
        } catch (e: ActivityNotFoundException) {
            context.toast(R.string.open_failed)
        }
    }
    if (uninstalling) Confirm(R.string.uninstall_title, R.string.uninstall_text, R.string.uninstall_confirm, { uninstalling = false }) {
        context.open(installer.uninstallIntent(Packages.PATCHED_MAPS))
    }
}
