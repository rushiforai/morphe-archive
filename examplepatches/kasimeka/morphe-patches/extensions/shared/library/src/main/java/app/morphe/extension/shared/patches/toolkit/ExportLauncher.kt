package app.morphe.extension.shared.patches.toolkit

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.StatFs
import android.provider.Settings
import android.text.InputType
import android.widget.LinearLayout
import android.widget.Toast
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.source.PhoneFolder
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs
import java.util.concurrent.Executor

/**
 * Starting work from the Free up storage page: an unfinished run first, then the room on the phone,
 * the connection and the battery, then the start itself. A phone folder skips the download checks.
 */
internal class ExportLauncher(
    private val activity: Activity,
    private val theme: Theme,
    private val account: AccountInfo,
    private val io: Executor,
) {
    private val density = activity.resources.displayMetrics.density
    private val main = Handler(Looper.getMainLooper())
    private val engine: MediaExportEngine
        get() = MediaExportEngine.getInstance(activity)

    fun confirmSafeOffload(items: List<MediaItem>) {
        val message =
            SafeOffloadText.confirmation(
                items.size,
                ExportText.formatBytes(ExportPreflight.totalBytes(items)),
                items.count { it.quotaBytes > 0 },
            )
        ToolkitDialogs.confirm(
            activity,
            "Free up storage",
            message,
            "Start",
            { export(items, ExportMode.SAFE_OFFLOAD) },
        )
    }

    fun export(items: List<MediaItem>, mode: ExportMode) {
        if (engine.hasResumableOrActiveSession()) {
            offerExistingRun(items, mode)
        } else {
            checkStorage(items, mode)
        }
    }

    /** Re-uploads [folder]'s files free and trashes their originals; [progress] gets each step. */
    fun offloadFolder(folder: PhoneFolder, progress: (String) -> Unit) {
        val needsAccess =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                !Environment.isExternalStorageManager()
        if (needsAccess) {
            askAllFilesAccess()
            return
        }
        ToolkitDialogs.confirm(
            activity,
            "Free up storage from ${folder.name}?",
            "Each file in this folder whose original uses storage gets a small change so it " +
                "uploads as a new item, free of charge. Its original moves to the Photos trash " +
                "once the new upload is confirmed in your library.",
            "Start",
            { startFolder(folder, progress) },
        )
    }

    private fun startFolder(folder: PhoneFolder, progress: (String) -> Unit) {
        io.execute {
            val outcome =
                runCatching {
                        engine.folderOffload.offload(account, folder.dir) { step ->
                            main.post { progress(step) }
                        }
                    }
                    .fold(
                        { "Re-uploaded $it file(s) from ${folder.name}" },
                        { "Could not free up ${folder.name}: ${it.message}" },
                    )
            main.post { progress(outcome) }
        }
    }

    private fun askAllFilesAccess() {
        ToolkitDialogs.confirm(
            activity,
            "Allow All files access",
            "Re-uploading files from a phone folder changes them in place, which needs All " +
                "files access. Allow it in Settings, then try again.",
            "Open Settings",
        ) {
            val intent =
                Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:${activity.packageName}"),
                )
            runCatching { activity.startActivity(intent) }
                .onFailure { toast("File access settings unavailable") }
        }
    }

    private fun offerExistingRun(items: List<MediaItem>, mode: ExportMode) {
        val snap = engine.snapshot
        val paused = snap.state == SessionState.PAUSED
        val remaining = snap.pendingCount + snap.activeCount
        val title = if (snap.state == SessionState.RUNNING) "Already running" else "Unfinished run"
        ToolkitDialogs.dualAction(
            activity,
            title,
            "The queue has $remaining item(s) left (" +
                "${ExportText.formatBytes(snap.downloadedBytes)} / " +
                "${ExportText.formatBytes(snap.totalEstimatedBytes)}).",
            if (paused) "Resume" else "Open queue",
            {
                if (paused) {
                    ExportForegroundService.control(activity, QueueControl.RESUME)
                }
                ExportQueueDialog.show(activity)
            },
            "Replace with these ${items.size}",
            { checkStorage(items, mode) },
        )
    }

    private fun checkStorage(items: List<MediaItem>, mode: ExportMode) {
        val free =
            runCatching { StatFs(Environment.getExternalStorageDirectory().path).availableBytes }
                .getOrNull()
        val plan = free?.let { StoragePlan.forDownload(ExportPreflight.totalBytes(items), it) }
        when (plan) {
            null,
            StoragePlan.Fits -> checkConnection(items, mode)
            is StoragePlan.TooBig -> askToFit(items, mode, plan)
        }
    }

    private fun askToFit(items: List<MediaItem>, mode: ExportMode, plan: StoragePlan.TooBig) {
        val field = ToolkitWidgets.field(activity, density, theme, "Gigabytes to keep free")
        field.input.inputType = InputType.TYPE_CLASS_NUMBER
        field.input.setText(Reserve.DEFAULT.gigabytes.toString())
        val pad = (DIALOG_PAD_DP * density).toInt()
        val content =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad / 2, pad, 0)
                addView(field.view)
            }
        Dialogs.builder(activity)
            .setTitle("Not enough space on this phone")
            .setMessage(
                "These items need about ${ExportText.formatBytes(plan.neededBytes)}; this phone " +
                    "has ${ExportText.formatBytes(plan.freeBytes)} free. Queue the largest items " +
                    "that fit, keeping this much free, or queue everything and let the queue " +
                    "wait for space."
            )
            .setView(content)
            .setPositiveButton("Fit free space") { _, _ ->
                val reserve = Reserve.parse(field.input.text?.toString().orEmpty())
                if (reserve == null) {
                    toast("Keep at least ${Reserve.MIN_GB} GB free")
                } else {
                    fit(items, mode, plan, reserve)
                }
            }
            .setNeutralButton("Queue everything") { _, _ -> checkConnection(items, mode) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun fit(
        items: List<MediaItem>,
        mode: ExportMode,
        plan: StoragePlan.TooBig,
        reserve: Reserve,
    ) {
        val batch =
            SmartBatch.select(
                items,
                reserve.budgetOf(plan.freeBytes),
                engine.ledger.getPublishedItemKeys(),
            )
        if (batch.items.isEmpty()) {
            toast("Nothing fits while keeping ${reserve.gigabytes} GB free")
            return
        }
        toast(
            "Queued ${batch.items.size} of ${items.size} items " +
                "(${ExportText.formatBytes(batch.totalBytes)})"
        )
        checkConnection(batch.items, mode)
    }

    private fun checkConnection(items: List<MediaItem>, mode: ExportMode) {
        val warning =
            ExportPreflight.network(
                ExportPreflight.needsNetwork(items),
                MediaExportEngine.isNetworkConnected(activity),
                MediaExportEngine.isMeteredConnection(activity),
                ExportPreflight.totalBytes(items),
            )
        if (warning == null) {
            checkBatteryThenStart(items, mode)
        } else {
            PhenotypeFlagManager.createM3MessageDialog(
                    activity,
                    warning.title,
                    warning.message,
                    warning.action,
                    { checkBatteryThenStart(items, mode) },
                    warning.tone,
                )
                .show()
        }
    }

    private fun checkBatteryThenStart(items: List<MediaItem>, mode: ExportMode) {
        val power = activity.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (power == null || power.isIgnoringBatteryOptimizations(activity.packageName)) {
            start(items, mode)
            return
        }
        ToolkitDialogs.dualAction(
            activity,
            "Keep running in the background",
            "Large runs take hours. Android keeps them going with the screen off only when " +
                "Google Photos may use the battery without restrictions.",
            "Allow",
            {
                requestUnrestrictedBattery()
                start(items, mode)
            },
            "Start anyway",
            { start(items, mode) },
        )
    }

    private fun requestUnrestrictedBattery() {
        val direct =
            Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${activity.packageName}"),
            )
        runCatching { activity.startActivity(direct) }
            .recoverCatching {
                activity.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
    }

    private fun start(items: List<MediaItem>, mode: ExportMode) {
        engine.prepareNewSession(account, items, mode == ExportMode.SAFE_OFFLOAD)
        ExportForegroundService.startExport(activity)
        ExportStatusPopup(activity, density, theme).show()
    }

    private fun toast(message: String) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val DIALOG_PAD_DP = 20
    }
}
