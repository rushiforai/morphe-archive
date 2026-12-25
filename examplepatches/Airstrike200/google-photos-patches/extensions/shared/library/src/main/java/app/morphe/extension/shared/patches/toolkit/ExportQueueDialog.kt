@file:Suppress("MagicNumber") // layout: dp and text sizes

package app.morphe.extension.shared.patches.toolkit

import android.app.Activity
import android.app.Dialog
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.settings.MorpheUiPrimitives
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.settings.ThemeAttributes
import app.morphe.extension.shared.ui.Dialogs
import app.morphe.extension.shared.ui.ListRows

/** What the queue page asks as soon as it has read the queue. */
internal enum class QueuePrompt {
    NONE,

    /** The notification's Cancel: confirm before cancelling. */
    CONFIRM_CANCEL;

    companion object {
        const val EXTRA = "morphe_queue_prompt"

        @JvmStatic
        fun fromExtra(extra: String?): QueuePrompt =
            entries.firstOrNull { it.name == extra } ?: NONE
    }
}

/** The export queue: a plain page with the run's status, its items and its controls. */
internal object ExportQueueDialog {
    @JvmStatic
    @JvmOverloads
    fun show(activity: Activity?, prompt: QueuePrompt = QueuePrompt.NONE) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            return
        }
        QueuePage(activity, prompt).open()
    }
}

private const val REFRESH_MS = 750L
private const val PROGRESS_MAX = 1000
private const val ERROR_FALLBACK = 0xFFB3261E.toInt()

/** What one refresh read from the engine, built off the main thread. */
private data class QueueView(
    val screen: QueueScreen,
    val items: List<ExportSessionLedger.EntrySnapshot>,
    val totalCount: Int,
)

/**
 * The page's engine: loading it reads the saved queue from disk, so it happens off the main thread.
 */
private sealed interface Source {
    data object Loading : Source

    data class Ready(val engine: MediaExportEngine) : Source
}

private class QueuePage(private val activity: Activity, prompt: QueuePrompt) {
    private val theme = Theme.get(activity)
    private val rows = ListRows(activity, theme)
    private val main = Handler(Looper.getMainLooper())
    private val worker = HandlerThread("MorpheQueue").apply { start() }
    private val background = Handler(worker.looper)
    private val dialog = Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar)
    private val errorColour = ThemeAttributes.colour(activity, "colorError") ?: ERROR_FALLBACK
    @Volatile private var source: Source = Source.Loading
    @Volatile private var selected = Pill.ALL
    // Asked once, on the first refresh that shows the queue; main thread only.
    private var prompt = prompt
    private val displayed = ArrayList<ExportSessionLedger.EntrySnapshot>()
    private val adapter = RowAdapter()

    private val summary =
        TextView(activity).apply {
            text = "Loading the queue…"
            textSize = 14f
            setTextColor(theme.textPrimary)
            setPadding(rows.dip(16), rows.dip(8), rows.dip(16), rows.dip(8))
        }
    private val progress =
        (NativeWidgets.linearProgress(activity)
                ?: ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal))
            .apply { max = PROGRESS_MAX }
    private val showRow = rows.row("Show", Pill.ALL.label, ::pickFilter)
    private val clearRow =
        rows.row("Clear queue", "Remove finished items, or everything", ::askClear).apply {
            view.visibility = View.GONE
        }
    private val retryButton = button("Retry failed", NativeWidgets.ButtonStyle.TONAL)
    private val pauseButton = button("Pause", NativeWidgets.ButtonStyle.FILLED)
    private val resumeButton = button("Resume", NativeWidgets.ButtonStyle.FILLED)
    private val cancelButton = button("Cancel", NativeWidgets.ButtonStyle.OUTLINED)
    private val footer =
        LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            visibility = View.GONE
            setPadding(rows.dip(16), rows.dip(8), rows.dip(16), rows.dip(16))
            listOf(retryButton, pauseButton, resumeButton, cancelButton).forEach { button ->
                addView(
                    button,
                    LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = rows.dip(8) },
                )
            }
        }

    private val refresh =
        object : Runnable {
            override fun run() {
                val view = read()
                main.post { show(view) }
                background.postDelayed(this, REFRESH_MS)
            }
        }

    fun open() {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.let { MorpheUiPrimitives.applyWindowChrome(it, theme) }
        val topBar = rows.topBar("Export queue", null) { dialog.dismiss() }
        val list =
            ListView(activity).apply {
                adapter = this@QueuePage.adapter
                divider = null
            }
        val root =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(theme.surface)
                addView(topBar)
                addView(summary)
                addView(
                    progress,
                    LinearLayout.LayoutParams(MATCH, WRAP).apply {
                        setMargins(rows.dip(16), 0, rows.dip(16), rows.dip(8))
                    },
                )
                addView(showRow.view)
                addView(clearRow.view)
                addView(list, LinearLayout.LayoutParams(MATCH, 0, 1f))
                addView(footer)
            }
        wireActions()
        MorpheUiPrimitives.applyEdgeToEdgeInsets(
            root,
            topBar,
            footer,
            0,
            rows.dip(4),
            rows.dip(16),
            MorpheUiPrimitives.resolveFallbackStatusBarHeight(
                activity,
                activity.resources.displayMetrics.density,
            ),
        )
        dialog.setOnDismissListener {
            background.removeCallbacksAndMessages(null)
            worker.quitSafely()
            main.removeCallbacksAndMessages(null)
        }
        dialog.setContentView(root)
        dialog.show()
        dialog.window?.setLayout(MATCH, MATCH)
        background.post(::load)
    }

    private fun load() {
        val engine = MediaExportEngine.getInstance(activity)
        source = Source.Ready(engine)
        if (engine.ledger.mode == ExportMode.SAFE_OFFLOAD) {
            Thread(
                    {
                        BackupFolderEnforcer.keepOutOfAutoBackup(activity)
                        engine.verifyPendingUploads()
                    },
                    "MorpheQueueRefresh",
                )
                .start()
        }
        refresh.run()
    }

    private fun read(): QueueView? =
        when (val current = source) {
            Source.Loading -> {
                null
            }
            is Source.Ready -> {
                val chosen = selected
                val snap = current.engine.snapshot
                QueueView(
                    QueueScreen.forSession(snap, chosen),
                    QueueFilter.select(current.engine.ledger.getSnapshots(), chosen),
                    snap.totalCount,
                )
            }
        }

    private fun refreshSoon() {
        background.removeCallbacks(refresh)
        background.post(refresh)
    }

    private fun withEngine(action: (MediaExportEngine) -> Unit) {
        (source as? Source.Ready)?.let { action(it.engine) }
    }

    private fun button(label: String, style: NativeWidgets.ButtonStyle): Button =
        NativeWidgets.button(activity, label, style) ?: Button(activity).apply { text = label }

    private fun pickFilter() {
        val pills = Pill.entries
        Dialogs.builder(activity)
            .setTitle("Show")
            .setSingleChoiceItems(pills.map { it.label }.toTypedArray(), pills.indexOf(selected)) {
                picker,
                which ->
                picker.dismiss()
                selected = pills[which]
                rows.setSummary(showRow, selected.label)
                refreshSoon()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun wireActions() {
        pauseButton.setOnClickListener { apply(QueueControl.PAUSE) }
        resumeButton.setOnClickListener { apply(QueueControl.RESUME) }
        cancelButton.setOnClickListener { confirmCancel() }
        retryButton.setOnClickListener {
            withEngine { engine ->
                background.post {
                    if (engine.prepareRetryFailed()) {
                        ExportForegroundService.startExport(activity)
                        main.post {
                            Toast.makeText(activity, "Retrying unfinished items", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                    refreshSoon()
                }
            }
        }
    }

    private fun apply(control: QueueControl) {
        ExportForegroundService.control(activity, control)
        refreshSoon()
    }

    private fun askClear() {
        Dialogs.builder(activity)
            .setTitle("Clear the queue")
            .setItems(arrayOf("Clear finished items", "Clear everything")) { _, which ->
                if (which == 0) {
                    runClear(everything = false)
                } else {
                    confirmClearEverything()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun confirmClearEverything() {
        Dialogs.builder(activity)
            .setTitle("Clear everything?")
            .setMessage(
                "The run stops and every item leaves the queue. Items still waiting for their " +
                    "upload or trash are no longer watched, so their originals stay in Photos " +
                    "and are not trashed. Copies already saved stay on this device and in your " +
                    "library."
            )
            .setNegativeButton("Keep queue", null)
            .setPositiveButton("Clear everything") { _, _ -> runClear(everything = true) }
            .show()
    }

    private fun runClear(everything: Boolean) {
        withEngine { engine ->
            background.post {
                val removed = engine.clearQueue(everything)
                main.post {
                    Toast.makeText(activity, "Cleared $removed item(s)", Toast.LENGTH_SHORT).show()
                }
                refreshSoon()
            }
        }
    }

    private fun confirmCancel() {
        Dialogs.builder(activity)
            .setTitle("Cancel the queue?")
            .setMessage(
                "Downloads stop and no more originals are moved to the trash. Copies already " +
                    "saved stay on this device, and every item keeps its current status. A " +
                    "cancelled queue cannot be resumed."
            )
            .setNegativeButton("Keep queue", null)
            .setPositiveButton("Cancel queue") { _, _ -> apply(QueueControl.CANCEL) }
            .show()
    }

    private fun show(view: QueueView?) {
        if (view == null || !dialog.isShowing) {
            return
        }
        val screen = view.screen
        summary.text = screen.summary
        progress.progress = screen.progressPermille
        rows.setSummary(showRow, screen.pills.firstOrNull { it.selected }?.label ?: selected.label)
        displayed.clear()
        displayed.addAll(view.items)
        adapter.notifyDataSetChanged()
        clearRow.view.visibility = visible(view.totalCount > 0)
        renderFooter(screen.footer)
        askPrompt(screen.footer)
    }

    private fun renderFooter(actions: List<FooterAction>) {
        retryButton.visibility = visible(FooterAction.RetryFailed in actions)
        pauseButton.visibility = visible(FooterAction.Control(QueueControl.PAUSE) in actions)
        resumeButton.visibility = visible(FooterAction.Control(QueueControl.RESUME) in actions)
        cancelButton.visibility = visible(FooterAction.Control(QueueControl.CANCEL) in actions)
        footer.visibility = visible(actions.isNotEmpty())
    }

    private fun askPrompt(actions: List<FooterAction>) {
        val asked = prompt
        prompt = QueuePrompt.NONE
        when (asked) {
            QueuePrompt.NONE -> Unit
            QueuePrompt.CONFIRM_CANCEL ->
                if (FooterAction.Control(QueueControl.CANCEL) in actions) {
                    confirmCancel()
                }
        }
    }

    private inner class RowAdapter : BaseAdapter() {
        override fun getCount(): Int = displayed.size

        override fun getItem(position: Int): Any = displayed[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val holder = convertView?.tag as? RowHolder ?: RowHolder()
            val item = displayed[position]
            holder.name.text = item.filename
            holder.size.text =
                if (item.totalBytes > 0L) ExportText.formatBytes(item.totalBytes) else ""
            val status = QueueRowStatus.describe(item)
            holder.detail.text = status.text
            holder.detail.setTextColor(toneColour(status.tone))
            return holder.row
        }
    }

    private inner class RowHolder {
        val name =
            TextView(activity).apply {
                textSize = 16f
                setTextColor(theme.textPrimary)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.MIDDLE
            }
        val size =
            TextView(activity).apply {
                textSize = 14f
                setTextColor(theme.textSecondary)
                setPadding(rows.dip(8), 0, 0, 0)
            }
        val detail =
            TextView(activity).apply {
                textSize = 14f
                setTextColor(theme.textSecondary)
            }
        val row: LinearLayout =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                minimumHeight = rows.dip(64)
                setPadding(rows.dip(16), rows.dip(10), rows.dip(16), rows.dip(10))
                addView(
                    LinearLayout(activity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(name, LinearLayout.LayoutParams(0, WRAP, 1f))
                        addView(size)
                    }
                )
                addView(detail)
            }

        init {
            row.tag = this
        }
    }

    private fun toneColour(tone: RowTone): Int =
        when (tone) {
            RowTone.PRIMARY -> theme.primary
            RowTone.SUCCESS -> theme.primary
            RowTone.DANGER -> errorColour
            RowTone.SECONDARY -> theme.textSecondary
        }

    private fun visible(shown: Boolean): Int = if (shown) View.VISIBLE else View.GONE

    private companion object {
        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
