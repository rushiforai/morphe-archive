package app.morphe.extension.shared.diagnostics

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs

private const val PAD_DP = 16
private const val LOG_TEXT_SP = 11f
private const val LOG_HEIGHT_FRACTION = 0.55f
private const val SEARCH_DELAY_MS = 300L
private const val SEARCH_HINT = "Search logs"

/** Ways to send a session out of the app. */
private enum class SendAction(val label: String, val format: ReportFormat) {
    SHARE_REPORT("Share report (.md)", ReportFormat.MARKDOWN),
    SHARE_LOG("Share log (.log)", ReportFormat.LOG),
    SAVE_REPORT("Save report to Downloads", ReportFormat.MARKDOWN),
    SAVE_LOG("Save log to Downloads", ReportFormat.LOG),
    COPY_REPORT("Copy report for GitHub", ReportFormat.MARKDOWN),
}

/** One session's log, with a search field, a level filter and send actions. */
internal class SessionPage(
    private val activity: Activity,
    private val session: SessionLogManager.SessionInfo,
) {
    private val handler = Handler(Looper.getMainLooper())
    private val theme = Theme.get(activity)
    private var filter = LogFilter()
    private val logText =
        TextView(activity).apply {
            typeface = Typeface.MONOSPACE
            textSize = LOG_TEXT_SP
            setTextColor(theme.textPrimary)
            setTextIsSelectable(true)
            text = "Loading..."
        }
    private val scroll = ScrollView(activity).apply { addView(logText) }
    private val reload = Runnable { load() }

    fun open() {
        val dialog =
            Dialogs.builder(activity)
                .setTitle(sessionTitle(session))
                .setView(content())
                .setPositiveButton("Send", null)
                .setNeutralButton("Filter", null)
                .setNegativeButton("Close", null)
                .create()
        // Set after show so these buttons keep the dialog open.
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { chooseSend() }
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { chooseLevel() }
        }
        dialog.setOnDismissListener { handler.removeCallbacks(reload) }
        dialog.show()
        load()
    }

    private fun content(): LinearLayout {
        val pad = dip(PAD_DP)
        val logHeight =
            (activity.resources.displayMetrics.heightPixels * LOG_HEIGHT_FRACTION).toInt()
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, 0, pad, 0)
            session.crashSummary?.let { summary ->
                addView(
                    TextView(activity).apply {
                        text = summary
                        setTextColor(theme.textSecondary)
                    }
                )
            }
            addView(searchField())
            addView(
                scroll,
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, logHeight),
            )
        }
    }

    private fun searchField(): View {
        val native = NativeWidgets.textField(activity, SEARCH_HINT)
        val input = native?.second ?: EditText(activity).apply { hint = SEARCH_HINT }
        input.setSingleLine()
        input.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) =
                    Unit

                override fun afterTextChanged(s: Editable?) {
                    filter = filter.copy(query = s?.toString().orEmpty())
                    handler.removeCallbacks(reload)
                    handler.postDelayed(reload, SEARCH_DELAY_MS)
                }
            }
        )
        return native?.first ?: input
    }

    private fun load() {
        val requested = filter
        DiagnosticsDialog.inBackground(
            activity,
            { SessionLogManager.readSession(session, requested) },
        ) { text ->
            // A newer filter has its own load on the way.
            if (requested == filter) {
                logText.text = text
                scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            }
        }
    }

    private fun chooseLevel() {
        val levels = LogLevelFilter.entries
        Dialogs.builder(activity)
            .setTitle("Show")
            .setSingleChoiceItems(
                levels.map { it.label }.toTypedArray(),
                levels.indexOf(filter.level),
            ) { picker, which ->
                picker.dismiss()
                filter = filter.copy(level = levels[which])
                load()
            }
            .show()
    }

    private fun chooseSend() {
        val actions = SendAction.entries
        Dialogs.builder(activity)
            .setTitle("Send diagnostics")
            .setItems(actions.map { it.label }.toTypedArray()) { _, which ->
                prepare(actions[which])
            }
            .show()
    }

    private fun prepare(action: SendAction) {
        val current = filter
        DiagnosticsDialog.inBackground(
            activity,
            { SessionLogManager.buildReport(session, current, action.format) },
        ) { text ->
            review(action, current, text)
        }
    }

    private fun review(action: SendAction, current: LogFilter, text: String) {
        val preview =
            TextView(activity).apply {
                typeface = Typeface.MONOSPACE
                textSize = LOG_TEXT_SP
                setTextIsSelectable(true)
                this.text = text
                setPadding(dip(PAD_DP), 0, dip(PAD_DP), 0)
            }
        Dialogs.builder(activity)
            .setTitle("Review before sending")
            .setMessage("Secrets are removed, but technical device information remains.")
            .setView(ScrollView(activity).apply { addView(preview) })
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue") { _, _ -> perform(action, current, text) }
            .show()
    }

    private fun perform(action: SendAction, current: LogFilter, text: String) {
        when (action) {
            SendAction.SHARE_REPORT,
            SendAction.SHARE_LOG -> {
                share(action.format, current, text)
            }
            SendAction.SAVE_REPORT,
            SendAction.SAVE_LOG -> {
                save(action.format, current, text)
            }
            SendAction.COPY_REPORT -> {
                ReportActions.copy(activity, text)
                DiagnosticsDialog.toast(activity, "Copied report")
            }
        }
    }

    private fun share(format: ReportFormat, current: LogFilter, text: String) {
        val scope = if (current.isActive) " - ${current.description}" else ""
        val subject = "Morphe Photos Diagnostics (${session.id}$scope)"
        DiagnosticsDialog.inBackground(
            activity,
            { ReportActions.writeShareFile(activity, format, text) },
        ) { uri ->
            runCatching { activity.startActivity(ReportActions.shareIntent(uri, format, subject)) }
                .onFailure {
                    Logger.printException({ "Could not share diagnostics" }, it)
                    DiagnosticsDialog.toast(activity, "Failed to share: ${it.message}")
                }
        }
    }

    private fun save(format: ReportFormat, current: LogFilter, text: String) {
        val name = exportFileName(session, current, format)
        DiagnosticsDialog.inBackground(
            activity,
            { ReportActions.saveToDownloads(activity, name, format, text) },
        ) { location ->
            DiagnosticsDialog.toast(activity, "Saved to $location")
        }
    }

    private fun dip(value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()
}
