package tw.pamogug.manager.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import tw.pamogug.manager.Pages
import tw.pamogug.manager.R
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.update.UpdateFlow
import tw.pamogug.manager.update.UpdateStep

/** The version that is running. One tap asks GitHub for a newer one. */
@Composable
fun UpdateButton(flow: UpdateFlow, step: UpdateStep) =
    SmallButton(R.drawable.ic_refresh, stringResource(R.string.update_check, flow.installed), step != UpdateStep.Checking) { flow.check() }

/** What GitHub said, and the way to the download. */
@Composable
fun UpdateBlock(step: UpdateStep) = Block {
    val context = LocalContext.current
    Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(12.dp)) {
        when (step) {
            UpdateStep.Checking -> {
                Note(stringResource(R.string.update_checking))
                Progress(null)
            }
            UpdateStep.Newest -> StatusLine(Status.OK, stringResource(R.string.update_newest))
            is UpdateStep.Newer -> Entry(R.drawable.ic_refresh, stringResource(R.string.update_newer, step.versionName), stringResource(R.string.update_how))
            UpdateStep.Offline -> StatusLine(Status.PROBLEM, stringResource(R.string.update_offline))
            UpdateStep.Limited -> StatusLine(Status.PROBLEM, stringResource(R.string.update_limited))
            UpdateStep.Unclear -> StatusLine(Status.PROBLEM, stringResource(R.string.update_unclear))
            UpdateStep.Idle -> {}
        }
    }
    when (step) {
        is UpdateStep.Newer -> OtherButton(R.string.update_page) { context.openPage("${Pages.RELEASES}/tag/v${step.versionName}") }
        UpdateStep.Offline, UpdateStep.Limited, UpdateStep.Unclear -> OtherButton(R.string.update_page) { context.openPage(Pages.RELEASES) }
        else -> {}
    }
}
