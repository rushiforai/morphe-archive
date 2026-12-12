package app.morphe.extension.shared.patches

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.SimpleAdapter
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs
import java.util.concurrent.Executor
import java.util.concurrent.Executors

private const val PAD_DP = 20
private const val LIST_HEIGHT_FRACTION = 0.4f
private const val TITLE_KEY = "title"
private const val SUMMARY_KEY = "summary"
private const val AUTO_DOWNLOAD_LABEL = "Auto-download AI models"

/** The AI model manager: model status, the auto-download switch, and repair and delete. */
internal object ModelManagerDialog {
    private val io = Executors.newSingleThreadExecutor()

    fun show(activity: Activity?) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            return
        }
        ModelManagerPage(activity, io).open()
    }
}

/** What the page shows: waiting on a task, or the models as last read from disk. */
private sealed interface PageState {
    data object Working : PageState

    data class Ready(val snapshot: ModelSnapshot) : PageState
}

private class ModelManagerPage(private val activity: Activity, private val io: Executor) {
    private val app: Context = activity.applicationContext ?: activity
    private val main = Handler(Looper.getMainLooper())
    private val theme = Theme.get(activity)
    private var state: PageState = PageState.Working

    private val status =
        TextView(activity).apply {
            setTextColor(theme.textPrimary)
            text = "Checking models..."
        }
    private val progress =
        (NativeWidgets.linearProgress(activity)
                ?: ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal))
            .apply { isIndeterminate = true }
    private val autoDownload: CompoundButton =
        NativeWidgets.switch(activity, AUTO_DOWNLOAD_LABEL)
            ?: Switch(activity).apply { text = AUTO_DOWNLOAD_LABEL }
    private val list =
        ListView(activity).apply {
            setOnItemClickListener { _, _, position, _ -> onGroupTapped(position) }
        }
    private val dialog: AlertDialog =
        Dialogs.builder(activity)
            .setTitle("On-device AI models")
            .setView(content())
            .setPositiveButton("Check & repair", null)
            .setNeutralButton("Delete models", null)
            .setNegativeButton("Close", null)
            .create()

    fun open() {
        // Set after show so these buttons keep the dialog open.
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { repair() }
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { confirmDelete() }
        }
        dialog.show()
        refresh()
    }

    private fun content(): LinearLayout {
        val pad = dip(PAD_DP)
        val listHeight =
            (activity.resources.displayMetrics.heightPixels * LIST_HEIGHT_FRACTION).toInt()
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, 0, pad, 0)
            addView(status)
            addView(progress)
            addView(autoDownload)
            addView(
                list,
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, listHeight),
            )
        }
    }

    private fun refresh() {
        work({ PhotosModelSeeder.snapshot(app) }) { enter(PageState.Ready(it)) }
    }

    private fun enter(next: PageState) {
        // The only writer of state; it also makes the views match it.
        state = next
        val ready = next as? PageState.Ready
        progress.visibility = if (ready == null) View.VISIBLE else View.INVISIBLE
        autoDownload.isEnabled = ready != null
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.isEnabled = ready != null
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.isEnabled =
            ready != null && ready.snapshot.cachedBytes > 0L
        ready?.let { render(it.snapshot) }
    }

    private fun render(snapshot: ModelSnapshot) {
        status.text = statusText(snapshot)
        autoDownload.setOnCheckedChangeListener(null)
        autoDownload.isChecked = snapshot.autoDownload == AutoDownload.ON
        autoDownload.setOnCheckedChangeListener { _, checked ->
            onAutoDownloadChanged(if (checked) AutoDownload.ON else AutoDownload.PAUSED)
        }
        list.adapter =
            SimpleAdapter(
                activity,
                snapshot.groups.map {
                    mapOf(TITLE_KEY to groupTitle(it.name), SUMMARY_KEY to groupSummary(it))
                },
                android.R.layout.simple_list_item_2,
                arrayOf(TITLE_KEY, SUMMARY_KEY),
                intArrayOf(android.R.id.text1, android.R.id.text2),
            )
    }

    private fun onAutoDownloadChanged(setting: AutoDownload) {
        work({ PhotosModelSeeder.setAutoDownload(app, setting) }) {
            toast(
                when (setting) {
                    AutoDownload.ON -> "Auto-download turned on"
                    AutoDownload.PAUSED -> "Auto-download paused"
                }
            )
            refresh()
        }
    }

    private fun onGroupTapped(position: Int) {
        val group = (state as? PageState.Ready)?.snapshot?.groups?.getOrNull(position)
        if (group == null || group.isComplete) {
            return
        }
        val title = groupTitle(group.name)
        work({ PhotosModelSeeder.downloadGroup(app, group.name) }) { ok ->
            toast(if (ok) "Installed $title" else "Some models for $title failed to download")
            refresh()
        }
        status.text = "Downloading $title..."
    }

    private fun repair() {
        val onProgress: (String) -> Unit = { step -> main.post { status.text = step } }
        work({ PhotosModelSeeder.repairAll(app, onProgress) }) { healthy ->
            toast(
                if (healthy) {
                    "All AI models passed the integrity check"
                } else {
                    "Some models are still missing or corrupt"
                }
            )
            refresh()
        }
    }

    private fun confirmDelete() {
        Dialogs.builder(activity)
            .setTitle("Delete cached AI models?")
            .setMessage(
                "Deletes the cached editing models and pauses auto-download. Library, backup and " +
                    "export are not affected; editing tools download models again when needed."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                work({ PhotosModelSeeder.deleteCachedModels(app) }) { freed ->
                    toast("Freed ${formatStorageBytes(freed)}")
                    refresh()
                }
            }
            .show()
    }

    // Runs [task] off the main thread while the page is Working, then [then] on the main thread.
    private fun <T> work(task: () -> T, then: (T) -> Unit) {
        enter(PageState.Working)
        io.execute {
            val result = runCatching(task)
            main.post {
                if (dialog.isShowing && !activity.isFinishing) {
                    result.onSuccess(then).onFailure {
                        Logger.printException({ "Model manager task failed" }, it)
                        toast("Failed: ${it.message}")
                        refresh()
                    }
                }
            }
        }
    }

    private fun toast(text: String) {
        Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
    }

    private fun dip(value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()
}
