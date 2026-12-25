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
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.source.FilterText
import app.morphe.extension.shared.patches.toolkit.source.ItemFilter
import app.morphe.extension.shared.patches.toolkit.source.PhoneFolder
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs
import java.util.concurrent.Executor

/**
 * Starting work from the Free up storage page: an unfinished run first, then the room on the phone,
 * the connection and the battery, then the start itself.
 */
internal class ExportLauncher(
    private val activity: Activity,
    private val theme: Theme,
    private val account: AccountInfo,
    private val io: Executor,
) {
    private val density = activity.resources.displayMetrics.density
    private val main = Handler(Looper.getMainLooper())

    // Main thread only.
    private var readingFolder = false

    /** One start on its way through the checks; [leftoverKeys] are uploads to withdraw with it. */
    private data class Run(
        val items: List<MediaItem>,
        val mode: ExportMode,
        val leftoverKeys: Set<String> = emptySet(),
    )

    private val engine: MediaExportEngine
        get() = MediaExportEngine.getInstance(activity)

    /** [filter] is the one [items] went through, to name it. */
    fun confirmSafeOffload(items: List<MediaItem>, filter: ItemFilter = ItemFilter.NONE) {
        val message =
            SafeOffloadText.confirmation(
                items.size,
                ExportText.formatBytes(ExportPreflight.totalBytes(items)),
                items.count { it.quotaBytes > 0 },
                localPlan(),
                FilterText.describe(filter),
            )
        ToolkitDialogs.confirm(
            activity,
            "Free up storage",
            message,
            "Start",
            { export(items, ExportMode.SAFE_OFFLOAD) },
        )
    }

    fun export(items: List<MediaItem>, mode: ExportMode) = export(Run(items, mode))

    private fun export(run: Run) {
        if (engine.hasResumableOrActiveSession()) {
            offerExistingRun(run)
        } else {
            checkStorage(run)
        }
    }

    /**
     * Finds the items behind [folder]'s files that [filter] allows, then asks to free them up;
     * [progress] gets each step.
     */
    fun offloadFolder(folder: PhoneFolder, filter: ItemFilter, progress: (String) -> Unit) {
        val needsAccess =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                !Environment.isExternalStorageManager()
        if (needsAccess) {
            askAllFilesAccess()
            return
        }
        if (readingFolder) {
            toast("Still reading the folder")
            return
        }
        readingFolder = true
        io.execute {
            val outcome = runCatching {
                FolderOffload.find(account, folder.dir, filter) { step ->
                    main.post { progress(step) }
                }
            }
            main.post {
                readingFolder = false
                outcome
                    .onSuccess { showFolder(folder, filter, it, progress) }
                    .onFailure {
                        Logger.printException({ "Could not read ${folder.dir}" }, it)
                        progress("Could not read ${folder.name}: ${it.message}")
                    }
            }
        }
    }

    private fun showFolder(
        folder: PhoneFolder,
        filter: ItemFilter,
        found: FolderOffload.Result,
        progress: (String) -> Unit,
    ) {
        if (found.items.isEmpty()) {
            progress(
                when {
                    found.filteredOutCount > 0 ->
                        "None of the ${found.filteredOutCount} file(s) in ${folder.name} that " +
                            "use storage pass your filters"
                    found.alreadyFreeCount > 0 ->
                        "${found.alreadyFreeCount} file(s) in ${folder.name} are already " +
                            "uploaded free"
                    else -> "No file in ${folder.name} has a cloud original using storage"
                }
            )
            return
        }
        progress("${found.items.size} file(s) in ${folder.name} use storage")
        if (activity.isFinishing || activity.isDestroyed) return
        ToolkitDialogs.confirm(
            activity,
            "Free up storage from ${folder.name}?",
            SafeOffloadText.folderConfirmation(
                found.items.size,
                ExportText.formatBytes(ExportPreflight.totalBytes(found.items)),
                localPlan(),
                found.alreadyFreeCount,
                FilterText.describe(filter),
            ),
            "Start",
            { export(Run(found.items, ExportMode.SAFE_OFFLOAD, found.leftoverKeys)) },
        )
    }

    private fun localPlan(): LocalOriginalsPlan =
        LocalOriginalsPlan.of(
            OffloadPrefs(activity).trashLocalOriginals(),
            LocalOriginalTrash.allowed(activity),
        )

    private fun askAllFilesAccess() {
        ToolkitDialogs.confirm(
            activity,
            "Allow All files access",
            "Reading every file in a phone folder and putting the copies back into it needs All " +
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

    private fun offerExistingRun(run: Run) {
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
            "Replace with these ${run.items.size}",
            { checkStorage(run) },
        )
    }

    private fun checkStorage(run: Run) {
        val free =
            runCatching { StatFs(Environment.getExternalStorageDirectory().path).availableBytes }
                .getOrNull()
        val plan = free?.let { StoragePlan.forDownload(ExportPreflight.totalBytes(run.items), it) }
        when (plan) {
            null,
            StoragePlan.Fits -> checkConnection(run)
            is StoragePlan.TooBig -> askToFit(run, plan)
        }
    }

    private fun askToFit(run: Run, plan: StoragePlan.TooBig) {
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
                    "has ${ExportText.formatBytes(plan.freeBytes)} free. Queue as many items as fit, " +
                    "keeping this much free, or queue everything and let the queue wait for " +
                    "space."
            )
            .setView(content)
            .setPositiveButton("Fit free space") { _, _ ->
                val reserve = Reserve.parse(field.input.text?.toString().orEmpty())
                if (reserve == null) {
                    toast("Keep at least ${Reserve.MIN_GB} GB free")
                } else {
                    fit(run, plan, reserve)
                }
            }
            .setNeutralButton("Queue everything") { _, _ -> checkConnection(run) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun fit(
        run: Run,
        plan: StoragePlan.TooBig,
        reserve: Reserve,
    ) {
        val batch =
            SmartBatch.select(
                run.items,
                reserve.budgetOf(plan.freeBytes),
                engine.ledger.getPublishedItemKeys(),
            )
        if (batch.items.isEmpty()) {
            toast("Nothing fits while keeping ${reserve.gigabytes} GB free")
            return
        }
        toast(
            "Queued ${batch.items.size} of ${run.items.size} items " +
                "(${ExportText.formatBytes(batch.totalBytes)})"
        )
        checkConnection(run.copy(items = batch.items))
    }

    private fun checkConnection(run: Run) {
        val warning =
            ExportPreflight.network(
                ExportPreflight.needsNetwork(run.items),
                MediaExportEngine.isNetworkConnected(activity),
                MediaExportEngine.isMeteredConnection(activity),
                ExportPreflight.totalBytes(run.items),
            )
        if (warning == null) {
            checkBatteryThenStart(run)
        } else {
            PhenotypeFlagManager.createM3MessageDialog(
                    activity,
                    warning.title,
                    warning.message,
                    warning.action,
                    { checkBatteryThenStart(run) },
                    warning.tone,
                )
                .show()
        }
    }

    private fun checkBatteryThenStart(run: Run) {
        val power = activity.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (power == null || power.isIgnoringBatteryOptimizations(activity.packageName)) {
            start(run)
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
                start(run)
            },
            "Start anyway",
            { start(run) },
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

    private fun start(run: Run) {
        engine.prepareNewSession(account, run.items, run.mode == ExportMode.SAFE_OFFLOAD)
        if (run.leftoverKeys.isNotEmpty()) {
            // After the old queue is gone, or it would ask for them again.
            io.execute { ManualBackup.cancel(activity, account.accountId, run.leftoverKeys) }
        }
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
