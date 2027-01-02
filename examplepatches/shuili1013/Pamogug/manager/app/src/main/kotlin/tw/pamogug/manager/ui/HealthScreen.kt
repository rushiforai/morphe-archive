package tw.pamogug.manager.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.pamogug.core.Packages
import tw.pamogug.manager.Graph
import tw.pamogug.manager.R
import tw.pamogug.manager.flow.FlowState
import tw.pamogug.manager.health.Check
import tw.pamogug.manager.health.Fix
import tw.pamogug.manager.health.HealthProbe
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.health.checks
import tw.pamogug.manager.install.packageUri
import tw.pamogug.manager.microg.Microg
import tw.pamogug.manager.shizuku.ShellResult
import tw.pamogug.manager.shizuku.ShizukuShell
import tw.pamogug.manager.shizuku.ShizukuState

/** The checks, null until they are done. Every return to the app repeats them, as a fix is made elsewhere. */
@Composable
fun rememberChecks(probe: HealthProbe, state: FlowState, microg: Microg?, linksChanged: Int): List<Check>? {
    var visit by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        visit++
        onPauseOrDispose {}
    }
    val found by produceState<List<Check>?>(null, visit, state.installed, state.sourceIgnored, state.outdated, microg, linksChanged) {
        value = withContext(Dispatchers.IO) { checks(probe.facts(state.sourceIgnored, state.outdated)) }
    }
    return found
}

/** Follows Shizuku being started and stopped, also from its own app and back. */
@Composable
private fun rememberShizuku(shell: ShizukuShell): ShizukuState {
    var state by remember { mutableStateOf(shell.state()) }
    LifecycleResumeEffect(Unit) {
        state = shell.state()
        val end = shell.watch { state = shell.state() }
        onPauseOrDispose { end() }
    }
    return state
}

@Composable
fun HealthScreen(checks: List<Check>?, graph: Graph, hasOutput: Boolean, onLinksChanged: () -> Unit, onPatch: () -> Unit, onInstall: () -> Unit) {
    val context = LocalContext.current
    val microg = graph.microg
    val installer = graph.installer
    val shizuku = rememberShizuku(graph.shizuku)
    val scope = rememberCoroutineScope()
    var approving by remember { mutableStateOf(false) }
    val microgState by microg.state.collectAsStateWithLifecycle()
    Page {
        if (checks == null) Progress(null)
        else {
            val open = checks.count { it.status != Status.OK }
            Entry(
                R.drawable.ic_health,
                if (open == 0) stringResource(R.string.health_good) else stringResource(R.string.health_open, open),
                stringResource(R.string.health_intro),
            )
            checks.forEach { check ->
                if (check.fix == Fix.MICROG) CheckCard(check) { MicrogActions(microg, microgState, installer) }
                else CheckCard(check, shizuku) {
                    if (check.command != null && shizuku == ShizukuState.READY) {
                        OtherButton(if (approving) R.string.shizuku_running else R.string.shizuku_run, !approving) {
                            approving = true
                            scope.launch {
                                try {
                                    val said = when (graph.shizuku.approveLinks()) {
                                        // Its answer is not proof; what Android now says is.
                                        ShellResult.RAN, ShellResult.FAILED -> withContext(Dispatchers.IO) { graph.health.linksNow() }.said
                                        ShellResult.DENIED -> R.string.shizuku_denied
                                        ShellResult.STOPPED -> R.string.shizuku_stopped
                                    }
                                    context.toast(said)
                                    onLinksChanged()
                                } finally {
                                    approving = false
                                }
                            }
                        }
                    }
                    check.command?.let { command -> OtherButton(R.string.copy_command) { context.copy(command) } }
                    check.linkOwners.forEach { owner ->
                        OtherButton(stringResource(R.string.fix_link_owner, owner.label)) { context.openLinkSettings(owner.packageName) }
                    }
                    check.fix?.let { fix ->
                        OtherButton(fix.label) {
                            when (fix) {
                                Fix.PATCH -> onPatch()
                                Fix.REINSTALL -> if (hasOutput) onInstall() else onPatch()
                                else -> context.run(fix)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** What is wrong stays in view together with its fix; the explanation, and all about what is right, on a tap. */
@Composable
private fun CheckCard(check: Check, shizuku: ShizukuState = ShizukuState.READY, actions: @Composable ColumnScope.() -> Unit) {
    var opened by rememberSaveable(check.title) { mutableStateOf(false) }
    Block {
        Row(
            Modifier.fillMaxWidth().clickable(
                onClickLabel = stringResource(if (opened) R.string.less else R.string.more), role = Role.Button, onClick = { opened = !opened },
            ),
            Arrangement.spacedBy(14.dp), Alignment.CenterVertically,
        ) {
            StatusIcon(check.status)
            Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
                Text(stringResource(check.title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(
                        when (check.status) {
                            Status.OK -> R.string.status_ok
                            Status.WARNING -> R.string.status_warning
                            Status.PROBLEM -> R.string.status_problem
                            Status.UNKNOWN -> R.string.status_unknown
                        },
                    ),
                    color = check.status.color(), style = MaterialTheme.typography.labelLarge,
                )
            }
            Icon(
                painterResource(if (opened) R.drawable.ic_collapse else R.drawable.ic_expand), null, Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (opened) {
            Note(stringResource(check.detail.id, *check.detail.args.toTypedArray()))
            check.command?.let {
                SelectionContainer { Note(it) }
                when (shizuku) {
                    ShizukuState.MISSING -> Note(stringResource(R.string.shizuku_missing))
                    ShizukuState.STOPPED -> Note(stringResource(R.string.shizuku_stopped))
                    ShizukuState.READY -> {}
                }
                Note(stringResource(R.string.link_share_hint))
            }
        }
        if (opened || check.status != Status.OK) actions()
    }
}

private fun Context.copy(command: String) {
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(getString(R.string.copy_command), command))
    // Later versions show themselves what was copied.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) toast(R.string.copied)
}

private fun Context.openLinkSettings(packageName: String) = open(
    Intent(Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, packageUri(packageName)),
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(packageName)),
)

private fun Context.run(fix: Fix) = when (fix) {
    Fix.PATCH, Fix.REINSTALL, Fix.MICROG -> {}
    Fix.ENABLE_MAPS, Fix.PERMISSION -> openAppInfo(Packages.PATCHED_MAPS)
    Fix.LINKS -> openLinkSettings(Packages.PATCHED_MAPS)
    Fix.ANDROID_AUTO -> open(
        Intent(Intent.ACTION_VIEW, "market://details?id=${Packages.ANDROID_AUTO}".toUri()),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(Packages.ANDROID_AUTO)),
    )
}
