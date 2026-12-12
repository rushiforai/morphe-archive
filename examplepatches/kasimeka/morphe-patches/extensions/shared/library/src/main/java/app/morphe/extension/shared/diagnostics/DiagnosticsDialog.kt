package app.morphe.extension.shared.diagnostics

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs
import java.util.concurrent.Executors

/** The diagnostics screen: a list of recorded sessions, each opening a log viewer. */
object DiagnosticsDialog {
    private const val TITLE_KEY = "title"
    private const val SUMMARY_KEY = "summary"
    private const val BYTES_PER_KB = 1024
    private const val PAD_DP = 16

    private val io = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    @JvmStatic
    fun show(activity: Activity?) {
        if (activity == null || !activity.isAlive()) {
            return
        }
        inBackground(activity, ::loadRows) { showSessions(activity, it) }
    }

    /**
     * Runs [work] on the diagnostics thread, then [then] on the main thread if [activity] lives.
     */
    internal fun <T> inBackground(activity: Activity, work: () -> T, then: (T) -> Unit) {
        io.execute {
            val result = runCatching(work)
            main.post {
                if (activity.isAlive()) {
                    result.onSuccess(then).onFailure {
                        Logger.printException({ "Diagnostics task failed" }, it)
                        toast(activity, "Failed: ${it.message}")
                    }
                }
            }
        }
    }

    internal fun toast(activity: Activity, text: String) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show()
    }

    private fun loadRows(): List<SessionRow> =
        SessionLogManager.getAllSessions().map { SessionRow(it, it.file.length()) }

    private fun showSessions(activity: Activity, sessions: List<SessionRow>) {
        val builder =
            Dialogs.builder(activity)
                .setTitle("Diagnostics")
                .setNegativeButton("Close", null)
                .setNeutralButton("Clear old") { _, _ -> confirmClear(activity) }
        if (sessions.isEmpty()) {
            builder.setMessage("No sessions recorded yet.")
        } else {
            builder.setView(sessionList(activity, sessions))
        }
        val dialog = builder.create()
        dialog.setOnDismissListener {
            if (PhenotypeFlagManager.getCurrentOpenDialog() == dialog) {
                PhenotypeFlagManager.setCurrentOpenDialog(null)
            }
        }
        dialog.show()
        PhenotypeFlagManager.setCurrentOpenDialog(dialog)
        PhenotypeFlagManager.updateDockTabState(activity, PhenotypeFlagManager.DOCK_TAB_LOGS)
    }

    private fun sessionList(activity: Activity, sessions: List<SessionRow>): ListView {
        val rows = sessions.map {
            mapOf(TITLE_KEY to sessionTitle(it.session), SUMMARY_KEY to summary(it))
        }
        val adapter =
            SimpleAdapter(
                activity,
                rows,
                android.R.layout.simple_list_item_2,
                arrayOf(TITLE_KEY, SUMMARY_KEY),
                intArrayOf(android.R.id.text1, android.R.id.text2),
            )
        return ListView(activity).apply {
            this.adapter = adapter
            setOnItemClickListener { _, _, position, _ ->
                SessionPage(activity, sessions[position - headerViewsCount].session).open()
            }
            if (SessionLogManager.didLastSessionCrash()) {
                addHeaderView(previousCrashNote(activity), null, false)
            }
        }
    }

    private fun previousCrashNote(activity: Activity): TextView {
        val summary = SessionLogManager.getLastCrashSummary()?.takeIf { it.isNotBlank() }
        return TextView(activity).apply {
            text = "The previous session crashed" + summary?.let { ": $it" }.orEmpty()
            setTextColor(Theme.get(activity).textSecondary)
            val pad = (PAD_DP * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
    }

    private fun summary(row: SessionRow): String =
        row.session.crashSummary ?: "${row.sizeBytes / BYTES_PER_KB} KB"

    private fun confirmClear(activity: Activity) {
        Dialogs.builder(activity)
            .setTitle("Clear old sessions?")
            .setMessage("Deletes every previous session log. The current session is kept.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Clear") { _, _ ->
                inBackground(activity, SessionLogManager::clearOldSessions) {
                    toast(activity, "Cleared previous sessions")
                    show(activity)
                }
            }
            .show()
    }
}

internal data class SessionRow(val session: SessionLogManager.SessionInfo, val sizeBytes: Long)

internal fun Activity.isAlive(): Boolean = !isFinishing && !isDestroyed
