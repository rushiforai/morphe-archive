package tw.pamogug.manager.ui

import android.content.ActivityNotFoundException
import android.net.ConnectivityManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import tw.pamogug.manager.Pages
import tw.pamogug.manager.R
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.install.Installer
import tw.pamogug.manager.microg.MICROG
import tw.pamogug.manager.microg.MICROG_7
import tw.pamogug.manager.microg.Microg
import tw.pamogug.manager.microg.MicrogFlow
import tw.pamogug.manager.microg.MicrogState
import tw.pamogug.manager.microg.MicrogStep
import tw.pamogug.manager.microg.Problem
import tw.pamogug.manager.microg.installable
import tw.pamogug.manager.microg.megabytes

/** What can be done about MicroG as it is: the download with its progress, replacing another one, signing in. [compact] leaves out the way round. */
@Composable
fun ColumnScope.MicrogActions(flow: MicrogFlow, state: MicrogState, installer: Installer, compact: Boolean = false) {
    val context = LocalContext.current
    var metered by rememberSaveable { mutableStateOf(false) }
    var replacing by rememberSaveable { mutableStateOf(false) }
    var removing by rememberSaveable { mutableStateOf(false) }
    when (val present = state.present) {
        is Microg.Foreign -> {
            OtherButton(R.string.microg_replace) { replacing = true }
            OtherButton(R.string.microg_settings) { context.openMicrog(present.app.packageName) }
        }
        is Microg.Current -> OtherButton(R.string.microg_settings) { context.openMicrog(present.app.packageName) }
        is Microg.Older -> OtherButton(R.string.microg_settings) { context.openMicrog(present.app.packageName) }
        is Microg.Both -> {
            OtherButton(R.string.microg_settings_new) { context.openMicrog(present.app.packageName) }
            OtherButton(R.string.microg_remove) { removing = true }
        }
        is Microg.Disabled -> OtherButton(R.string.fix_app_info) {
            context.openAppInfo(present.app.packageName)
        }
        else -> {}
    }
    val arrived = when (val step = state.step) {
        is MicrogStep.Idle -> step.arrived
        is MicrogStep.Failed -> step.arrived
        else -> 0
    }
    if (state.present?.installable == true) {
        val step = state.step
        when (step) {
            is MicrogStep.Downloading -> {
                Note(stringResource(R.string.microg_downloading, megabytes(step.arrived), MICROG.megabytes))
                Progress(step.arrived.toFloat() / MICROG.size)
                OtherButton(R.string.cancel) { flow.cancel() }
            }
            MicrogStep.Verifying -> {
                Note(stringResource(R.string.microg_verifying))
                Progress(null)
            }
            is MicrogStep.Failed -> StatusLine(
                Status.PROBLEM,
                when (step.problem) {
                    Problem.NO_SPACE -> stringResource(R.string.microg_no_space, 2 * MICROG.megabytes)
                    Problem.CONNECTION -> stringResource(R.string.microg_connection)
                    Problem.INSECURE -> stringResource(R.string.microg_insecure)
                    Problem.REFUSED -> stringResource(R.string.microg_refused)
                    Problem.CORRUPT -> stringResource(R.string.microg_corrupt)
                    Problem.WRONG_APP -> stringResource(R.string.microg_wrong_app)
                },
            )
            else -> {}
        }
        if (step !is MicrogStep.Downloading && step != MicrogStep.Verifying) {
            val label = when {
                step is MicrogStep.Ready || arrived >= MICROG.size -> stringResource(R.string.microg_install)
                arrived > 0 -> stringResource(R.string.microg_resume, megabytes(MICROG.size - arrived))
                state.present is Microg.Older -> stringResource(R.string.microg_change, MICROG.megabytes)
                else -> stringResource(R.string.microg_download, MICROG.megabytes)
            }
            val start = {
                val network = context.getSystemService(ConnectivityManager::class.java)
                if (arrived < MICROG.size && step !is MicrogStep.Ready && network.isActiveNetworkMetered) metered = true else flow.start()
            }
            // Beside the main button of the screen it is the second in rank.
            if (compact || state.present is Microg.Older) OtherButton(label, onClick = start) else MainButton(R.drawable.ic_patch, label, onClick = start)
            if (!compact || step is MicrogStep.Failed) OtherButton(R.string.fix_microg) { context.openPage(Pages.MICROG) }
        }
    }
    if (metered) Confirm(
        R.string.microg_metered_title, stringResource(R.string.microg_metered_text, megabytes(MICROG.size - arrived)), R.string.microg_metered_confirm, { metered = false },
    ) { flow.start() }
    if (replacing) Confirm(R.string.microg_replace_title, R.string.microg_replace_text, R.string.microg_replace_confirm, { replacing = false }) {
        context.open(installer.uninstallIntent(MICROG.packageName))
    }
    if (removing) Confirm(R.string.microg_remove_title, R.string.microg_remove_text, R.string.microg_replace_confirm, { removing = false }) {
        context.open(installer.uninstallIntent(MICROG_7))
    }
}

/** Once per app, not per screen: opens Android's installer when a download is ready, then offers the sign-in. */
@Composable
fun MicrogInstall(flow: MicrogFlow, state: MicrogState, installer: Installer) {
    val context = LocalContext.current
    var allowing by rememberSaveable { mutableStateOf(false) }
    val result = rememberLauncherForActivityResult(StartActivityForResult()) { flow.refresh() }
    val install = {
        val ready = state.step as? MicrogStep.Ready
        val component = installer.systemInstaller()
        if (ready != null && component != null) {
            flow.installStarting()
            try {
                result.launch(installer.installIntent(installer.uriOf(ready.apk), component, asPlayStore = false))
            } catch (e: ActivityNotFoundException) {
                context.open()
            }
        }
    }
    val permission = rememberLauncherForActivityResult(StartActivityForResult()) { if (installer.allowed()) install() }
    LaunchedEffect(state.installNow) {
        if (!state.installNow) return@LaunchedEffect
        if (installer.allowed()) install() else {
            flow.installPostponed()
            allowing = true
        }
    }
    if (allowing) Confirm(R.string.allow_title, R.string.allow_text, R.string.allow_open, { allowing = false }) {
        permission.launch(installer.allowIntent())
    }
    if (state.justInstalled) Confirm(R.string.microg_done_title, if (state.present is Microg.Both) R.string.microg_done_both else R.string.microg_done_text, R.string.microg_done_confirm, flow::signInSeen, R.string.microg_done_later) {
        context.openMicrog(MICROG.packageName)
    }
}
