package tw.pamogug.manager.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import tw.pamogug.core.PatchState
import tw.pamogug.manager.Pages
import tw.pamogug.manager.R
import tw.pamogug.manager.flow.InputState
import tw.pamogug.manager.flow.PatchFlow
import tw.pamogug.manager.flow.PickError
import tw.pamogug.manager.flow.pickedFile
import tw.pamogug.manager.health.Status
import tw.pamogug.runner.InputProblem

/** Which original Maps to patch, and whether it is the right one. */
@Composable
fun FileScreen(flow: PatchFlow, onStarted: () -> Unit) {
    val context = LocalContext.current
    val state by flow.state.collectAsStateWithLifecycle()
    val run by flow.run.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) flow.pick(context.contentResolver.pickedFile(uri))
    }
    // Files apps know no type for .apkm, so every file can be chosen; the check afterwards decides.
    val pick = { picker.launch(arrayOf("*/*")) }
    val start = rememberStart(flow, onStarted)
    val input = state.input
    val versions = state.supported.joinToString(" / ") { it.versionName }
    val busy = run is PatchState.Running || input is InputState.Copying || input is InputState.Inspecting

    Page {
        Block {
            val (name, note) = when (input) {
                InputState.None -> stringResource(R.string.file_none) to null
                is InputState.Copying -> input.name to stringResource(R.string.file_copying)
                is InputState.Inspecting -> input.name to stringResource(R.string.file_inspecting)
                is InputState.Ready -> input.name to input.info.versionName
                is InputState.Unreadable -> input.name to null
            }
            Entry(R.drawable.ic_file, name, note ?: versions.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.file_needed, it) })
            when (input) {
                InputState.None -> {}
                is InputState.Copying -> Progress(input.total?.takeIf { it > 0 }?.let { input.copied.toFloat() / it })
                is InputState.Inspecting -> Progress(null)
                is InputState.Ready -> Checks(input, versions)
                is InputState.Unreadable -> StatusLine(Status.PROBLEM, stringResource(R.string.file_unreadable), input.message)
            }
            when (state.pickError) {
                null -> {}
                PickError.NO_SPACE -> StatusLine(Status.PROBLEM, stringResource(R.string.pick_no_space))
                PickError.UNREADABLE -> StatusLine(Status.PROBLEM, stringResource(R.string.pick_failed))
            }
        }
        if (state.bundleDamaged) StatusLine(Status.PROBLEM, stringResource(R.string.patch_bundle_damaged))
        if (state.patchable) {
            MainButton(R.drawable.ic_patch, stringResource(R.string.patch_start), !busy, start)
            OtherButton(R.string.file_pick_other, !busy, pick)
        } else {
            MainButton(R.drawable.ic_file, stringResource(R.string.file_pick), !busy, pick)
            state.supported.firstOrNull()?.let { maps -> OtherButton(R.string.file_open_page) { context.openPage(Pages.apkMirror(maps)) } }
            Note(stringResource(R.string.file_intro))
        }
    }
}

/** What was looked at, in the order it was; after the first fault nothing more is known. */
@Composable
private fun ColumnScope.Checks(input: InputState.Ready, versions: String) {
    val problem = input.problem
    if (problem == InputProblem.Unreadable) return StatusLine(Status.PROBLEM, stringResource(R.string.file_unreadable))
    val order = listOf(InputProblem.NotMaps::class, InputProblem.NotGoogleSigned::class, InputProblem.WrongVersion::class, InputProblem.MissingParts::class)
    val failed = if (problem == null) order.size else order.indexOf(problem::class)
    val texts = listOf(R.string.file_is_maps, R.string.file_is_google, R.string.file_is_supported, R.string.file_is_complete)
    texts.forEachIndexed { i, text ->
        when {
            i < failed ->
                if (text == R.string.file_is_supported && versions.isEmpty()) StatusLine(Status.UNKNOWN, stringResource(R.string.file_version_unknown))
                else StatusLine(Status.OK, stringResource(text))
            i == failed -> StatusLine(
                Status.PROBLEM,
                when (problem) {
                    is InputProblem.NotMaps -> stringResource(R.string.file_not_maps, problem.packageName)
                    InputProblem.NotGoogleSigned -> stringResource(R.string.file_not_google)
                    is InputProblem.WrongVersion -> stringResource(R.string.file_wrong_version, versions)
                    is InputProblem.MissingParts -> stringResource(R.string.file_missing_parts, problem.abi)
                    else -> stringResource(R.string.file_unreadable)
                },
            )
        }
    }
}

/** Starts a run, asking for its notification first. The run goes on whatever the answer is. */
@Composable
fun rememberStart(flow: PatchFlow, onStarted: () -> Unit = {}): () -> Unit {
    val context = LocalContext.current
    val begin = { flow.patch(); onStarted() }
    val notify = rememberLauncherForActivityResult(RequestPermission()) { begin() }
    return {
        val ask = Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (ask) notify.launch(Manifest.permission.POST_NOTIFICATIONS) else begin()
    }
}
