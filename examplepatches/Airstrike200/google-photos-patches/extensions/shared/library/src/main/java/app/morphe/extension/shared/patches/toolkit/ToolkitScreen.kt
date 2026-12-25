package app.morphe.extension.shared.patches.toolkit

import android.annotation.TargetApi
import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.source.FilterPage
import app.morphe.extension.shared.patches.toolkit.source.FilterText
import app.morphe.extension.shared.patches.toolkit.source.ItemFilter
import app.morphe.extension.shared.patches.toolkit.source.Purpose
import app.morphe.extension.shared.patches.toolkit.source.Source
import app.morphe.extension.shared.patches.toolkit.source.SourceLabels
import app.morphe.extension.shared.patches.toolkit.source.SourcePicker
import app.morphe.extension.shared.patches.toolkit.source.Sources
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs
import app.morphe.extension.shared.ui.ListPage
import app.morphe.extension.shared.ui.RadioChoice
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicInteger

/** What the page knows of its source's items. */
private sealed interface Found {
    data object Reading : Found

    data object Unreadable : Found

    data class Items(val items: List<MediaItem>) : Found
}

/**
 * The Free up storage page: configure source, action, and metadata options via dropdowns and
 * switches, then press the primary button to start.
 */
internal class ToolkitScreen(
    private val activity: Activity,
    private val io: Executor,
    private val account: AccountInfo,
) {
    private val theme = Theme.get(activity)
    private val page = ListPage(activity, theme)
    private val rows = page.rows
    private val main = Handler(Looper.getMainLooper())
    private val launcher = ExportLauncher(activity, theme, account, io)
    private val picker = SourcePicker(activity, io, account, LABELS)
    private val reads = AtomicInteger()

    private var source: Source = Source.Everything
    private var action: OffloadAction = OffloadAction.FREE_UP

    // Starts empty each time the page opens: a filter forgotten from last week would hide items.
    private var filter: ItemFilter = ItemFilter.NONE
    private var found: Found = Found.Reading

    private val sourceField = rows.dropdown("Photos", LABELS.describe(source), onClick = ::pickSource)
    private val filterField = rows.dropdown("Filters", NO_FILTERS, onClick = ::pickFilters)
    private val actionField =
        rows.dropdown("Action", action.title, action.summary(source), ::pickAction)

    private val statusText =
        TextView(activity).apply {
            text = READING
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(theme.textPrimary)
        }
    private val progress =
        (NativeWidgets.linearProgress(activity)
                ?: ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal))
            .apply { isIndeterminate = true }

    private val listButton = rows.outlinedButton("See these items", ::listItems)
    private val runButton = rows.filledButton(action.title, ::runSelectedAction)

    private val queueSummary =
        TextView(activity).apply {
            text = NOTHING_QUEUED
            textSize = 13f
            setTextColor(theme.textSecondary)
            setPadding(0, rows.dip(2), 0, rows.dip(10))
        }
    private val queueButton =
        rows.outlinedButton("Open export queue", ::openQueue).apply {
            layoutParams =
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
        }

    fun show() {
        page.add(rows.header("Options"))
        page.add(
            rows.card {
                addView(sourceField.view)
                addView(filterField.view)
                addView(actionField.view)
            }
        )

        page.add(rows.header("Keep on the copy"))
        page.add(
            rows.card {
                carryRows().forEach(::addView)
            }
        )

        page.add(rows.header("Local originals"))
        page.add(rows.card { addView(trashLocalRow()) })

        page.add(rows.header("Selection"))
        page.add(
            rows.card {
                addView(statusText)
                addView(
                    progress,
                    LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                        )
                        .apply { topMargin = rows.dip(8) },
                )
            }
        )
        page.add(listButton)
        page.add(runButton)

        page.add(rows.header("Export queue"))
        page.add(
            rows.card {
                addView(
                    TextView(activity).apply {
                        text = "Queue status"
                        textSize = 15f
                        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                        setTextColor(theme.textPrimary)
                    }
                )
                addView(queueSummary)
                addView(queueButton)
            }
        )

        renderAction()
        page.show(TITLE, account.accountName) { reads.incrementAndGet() }
        showQueue()
        read()
    }

    private fun carryRows(): List<View> {
        val prefs = OffloadPrefs(activity)
        return CarryPart.entries.map { part ->
            rows.switchRow(part.title, part.summary, part in prefs.carried()) { checked ->
                val now = prefs.carried()
                val next = if (checked) now + part else now - part
                prefs.setCarried(next)
            }
        }
    }

    private fun trashLocalRow(): View {
        val prefs = OffloadPrefs(activity)
        return rows.switchRow(
            "Trash local originals",
            "After a copy is confirmed in the cloud, move the local file it was made from to " +
                "Android's trash (kept about 30 days). Needs All files access.",
            prefs.trashLocalOriginals(),
        ) { checked ->
            prefs.setTrashLocalOriginals(checked)
            if (checked && !LocalOriginalTrash.allowed(activity)) {
                askForFileAccess()
            }
        }
    }

    // Android lets an app trash files it did not create only with a special access; it is granted
    // on a system page the user opens from here.
    private fun askForFileAccess() {
        val opened = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && openFileAccess()
        toast(
            if (opened) {
                "Allow All files access for Photos, then come back"
            } else {
                "Turn on All files access for Photos in the phone's Settings → Apps → Special access"
            }
        )
    }

    @TargetApi(Build.VERSION_CODES.R)
    private fun openFileAccess(): Boolean =
        runCatching {
                activity.startActivity(
                    Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        .setData(Uri.parse("package:${activity.packageName}"))
                )
            }
            .isSuccess

    private fun pickSource() {
        picker.pick("Which photos", source) { picked ->
            source = picked
            rows.setDropdownValue(sourceField, LABELS.describe(picked))
            val allowed = OffloadAction.forSource(picked)
            if (action !in allowed) {
                action = allowed.first()
            }
            renderAction()
            read()
        }
    }

    private fun pickAction() {
        val allowed = OffloadAction.forSource(source)
        if (allowed.size == 1) {
            toast("Phone folders can only free up storage")
            return
        }
        rows.showRadioDialog(
            title = "Action",
            choices = allowed.map { RadioChoice(it.title, it.summary(source)) },
            selectedIndex = allowed.indexOf(action).coerceAtLeast(0),
        ) { which ->
            action = allowed[which]
            renderAction()
        }
    }

    private fun renderAction() {
        rows.setDropdownValue(actionField, action.title, action.summary(source))
        runButton.text = action.title
        val any = (found as? Found.Items)?.items?.isNotEmpty() == true
        rows.setButtonEnabled(runButton, source is Source.Folder || any)
        rows.setButtonEnabled(listButton, any)
    }

    private fun runSelectedAction() {
        val items = (found as? Found.Items)?.items
        val current = source
        when {
            // The folder's files are read one by one; the library's view of them may lag.
            current is Source.Folder ->
                launcher.offloadFolder(current.folder, filter) { queueSummary.text = it }
            found is Found.Unreadable -> toast(UNREADABLE)
            items == null -> toast("Still reading your photos")
            items.isEmpty() -> toast(nothingFound())
            else ->
                when (action) {
                    OffloadAction.FREE_UP -> launcher.confirmSafeOffload(items, filter)
                    OffloadAction.SAVE_COPIES -> launcher.export(items, ExportMode.COPY)
                }
        }
    }

    private fun read() {
        val seq = reads.incrementAndGet()
        val reading = source
        val narrowing = filter
        found = Found.Reading
        statusText.text = READING
        progress.visibility = View.VISIBLE
        renderAction()
        io.execute {
            val items = Sources.filtered(account, reading, Purpose.OFFLOAD, narrowing)
            main.post {
                if (seq == reads.get()) {
                    found = items?.let { Found.Items(it) } ?: Found.Unreadable
                    progress.visibility = View.GONE
                    statusText.text =
                        when {
                            items == null -> UNREADABLE
                            items.isEmpty() -> nothingFound()
                            else -> OffloadAction.found(items, narrowing.order)
                        }
                    renderAction()
                }
            }
        }
    }

    private fun nothingFound(): String =
        if (filter.isSet) {
            "Nothing that uses storage passes your filters"
        } else {
            "Nothing here uses storage"
        }

    private fun pickFilters() {
        io.execute {
            val support = Sources.filterSupport(account)
            main.post {
                when {
                    activity.isFinishing || activity.isDestroyed -> Unit
                    support == null -> toast(UNREADABLE)
                    else ->
                        FilterPage(activity, theme, io, account, support, filter).show {
                            filter = it
                            rows.setDropdownValue(
                                filterField,
                                FilterText.describe(it).ifEmpty { NO_FILTERS },
                            )
                            read()
                        }
                }
            }
        }
    }

    /** The items by name, to check a filter by before anything runs. */
    private fun listItems() {
        val items = (found as? Found.Items)?.items.orEmpty()
        val shown = items.take(MAX_LISTED).map { OffloadAction.line(it) }.toTypedArray()
        val title =
            if (items.size > MAX_LISTED) {
                "First $MAX_LISTED of ${items.size} items"
            } else {
                "${items.size} items"
            }
        Dialogs.builder(activity)
            .setTitle(title)
            .setItems(shown, null)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showQueue() {
        // The export ledger can be large: read it off the main thread.
        io.execute {
            val snap = MediaExportEngine.getInstance(activity).snapshot
            val line =
                ExportBannerText.lineFor(
                    snap.state,
                    snap.pendingCount + snap.activeCount,
                    snap.downloadedBytes,
                    snap.totalEstimatedBytes,
                )
            main.post { queueSummary.text = line?.text ?: NOTHING_QUEUED }
        }
    }

    private fun openQueue() {
        ExportQueueDialog.show(activity)
    }

    private fun toast(message: String) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val TITLE = "Free up Google storage"
        private const val READING = "Reading…"
        private const val NO_FILTERS = "None"
        private const val UNREADABLE = "Photos' library could not be read. Try again in a moment"
        private const val MAX_LISTED = 300
        private const val NOTHING_QUEUED = "Nothing in progress"
        private val LABELS =
            SourceLabels(
                everything = "Everything that uses storage",
                album = "One album…",
                folder = "Files in a phone folder…",
            )
    }
}
