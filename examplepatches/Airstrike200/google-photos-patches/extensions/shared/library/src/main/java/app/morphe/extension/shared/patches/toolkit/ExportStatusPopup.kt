package app.morphe.extension.shared.patches.toolkit

import android.app.Activity
import android.app.AlertDialog
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionSnapshot
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs

/**
 * The short-lived dialog shown as an export starts; the run itself carries on in the background.
 */
internal class ExportStatusPopup(
    private val activity: Activity,
    private val density: Float,
    private val theme: Theme,
) {
    private val handler = Handler(Looper.getMainLooper())
    private val engine = MediaExportEngine.getInstance(activity)
    private val status = label().apply { text = "Preparing..." }
    private val active = label().apply { visibility = View.GONE }
    private val bar =
        (NativeWidgets.linearProgress(activity)
                ?: ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal))
            .apply { max = PROGRESS_MAX }
    private var dialog: AlertDialog? = null
    private val listener =
        object : MediaExportEngine.EngineListener {
            override fun onProgressUpdated(snapshot: SessionSnapshot) {
                handler.post { render(snapshot) }
            }

            override fun onSessionFinished(snapshot: SessionSnapshot) {
                handler.post { finish(snapshot) }
            }
        }

    fun show() {
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }
        val initial = engine.snapshot
        val pad = dip(PAD_DP)
        val content =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad / 2, pad, 0)
                addView(status)
                addView(active)
                addView(
                    bar,
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    ),
                )
            }
        engine.addListener(listener)
        dialog =
            Dialogs.builder(activity)
                .setTitle(if (initial.deleteFromCloudAfter) "Safe Offload" else "Exporting to DCIM")
                .setView(content)
                .setPositiveButton("View queue") { _, _ -> ExportQueueDialog.show(activity) }
                .setNeutralButton("Hide") { _, _ -> toastBackground() }
                .setNegativeButton("Cancel export") { _, _ ->
                    ExportQueueDialog.show(activity, QueuePrompt.CONFIRM_CANCEL)
                }
                .setOnDismissListener { engine.removeListener(listener) }
                .show()
        render(initial)
        handler.postDelayed(::hideToBackground, AUTO_HIDE_MS)
    }

    private fun render(snap: SessionSnapshot) {
        val shown = dialog ?: return
        if (!shown.isShowing) {
            return
        }
        val lines = ExportText.notification(snap)
        shown.setTitle(lines.title)
        status.text = lines.summary
        bar.progress =
            minOf(
                    PROGRESS_MAX.toLong(),
                    snap.downloadedBytes * PROGRESS_MAX / maxOf(1L, snap.totalEstimatedBytes),
                )
                .toInt()
        val first = snap.activeEntries.firstOrNull()
        active.visibility = if (first == null) View.GONE else View.VISIBLE
        if (first != null) {
            active.text =
                ExportText.activeDetail(first.filename, first.bytesDownloaded, first.totalBytes)
        }
    }

    private fun finish(snap: SessionSnapshot) {
        dialog?.takeIf { it.isShowing }?.dismiss()
        val visible = !activity.isFinishing && !activity.isDestroyed
        if (!visible || snap.state != SessionState.COMPLETED) {
            return
        }
        if (snap.failedCount == 0) {
            val message =
                ExportText.finished(snap.deleteFromCloudAfter, snap.doneCount, snap.trashedCount)
            Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
        } else {
            ExportQueueDialog.show(activity)
        }
    }

    private fun hideToBackground() {
        val shown = dialog ?: return
        if (shown.isShowing) {
            shown.dismiss()
            toastBackground()
        }
    }

    private fun toastBackground() {
        Toast.makeText(
                activity,
                "Export continuing in background. Check notifications.",
                Toast.LENGTH_SHORT,
            )
            .show()
    }

    private fun label(): TextView =
        TextView(activity).apply {
            textSize = TEXT_SP
            setTextColor(theme.textSecondary)
            setPadding(0, 0, 0, dip(PAD_DP / 2))
        }

    private fun dip(value: Int): Int = (value * density).toInt()

    private companion object {
        const val PROGRESS_MAX = 1000
        const val AUTO_HIDE_MS = 1500L
        const val PAD_DP = 20
        const val TEXT_SP = 14f
    }
}
