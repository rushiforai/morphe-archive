package app.morphe.extension.shared.patches.toolkit.dedup

import android.app.Activity
import android.graphics.Typeface
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.patches.toolkit.ExportText
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.ToolkitWidgets
import app.morphe.extension.shared.patches.toolkit.similarity.SimilarityThreshold
import app.morphe.extension.shared.patches.toolkit.source.SourceLabels
import app.morphe.extension.shared.patches.toolkit.source.SourcePicker
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs
import app.morphe.extension.shared.ui.ListPage
import app.morphe.extension.shared.ui.RadioChoice
import java.util.concurrent.Executor

/**
 * The Find duplicates page: configure source, compare limit, similarity threshold and keep rule via
 * dropdowns, then press Find duplicates to scan. Progress and results live in [session] so leaving
 * and returning to the page keeps them intact.
 */
internal class DedupScreen(
    private val activity: Activity,
    io: Executor,
    private val account: AccountInfo,
    private val session: DedupSession,
) {
    private val theme = Theme.get(activity)
    private val page = ListPage(activity, theme)
    private val rows = page.rows
    private val picker = SourcePicker(activity, io, account, LABELS)
    private val prefs = DedupPrefs(activity)

    private var settings: DedupSettings = prefs.load()

    private val sourceField =
        rows.dropdown("Photos", LABELS.describe(session.source), onClick = ::pickSource)
    private val limitField = rows.dropdown("Compare", settings.limit.label, onClick = ::pickLimit)
    private val thresholdField =
        rows.dropdown(
            "Similarity",
            SimilarityPreset.describe(settings.threshold),
            onClick = ::pickThreshold,
        )
    private val keepField =
        rows.dropdown("Keep", settings.keep.label, settings.keep.explanation, ::pickKeep)

    private val scanButton =
        rows.filledButton("Find duplicates") { session.startScan(activity, account, settings) }
    private val rescanButton =
        rows.outlinedButton("Scan again") { session.startScan(activity, account, settings) }.apply {
            visibility = View.GONE
        }
    private val cancelButton =
        rows.outlinedButton("Cancel scan") { session.cancelScan() }.apply {
            visibility = View.GONE
        }

    private val progress =
        (NativeWidgets.linearProgress(activity)
                ?: ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal))
            .apply {
                isIndeterminate = true
                visibility = View.GONE
            }
    private val progressLabel =
        TextView(activity).apply {
            textSize = 13f
            setTextColor(theme.textSecondary)
            setPadding(rows.dip(16), rows.dip(4), rows.dip(16), rows.dip(4))
            visibility = View.GONE
        }

    private val resultHeadline =
        TextView(activity).apply {
            textSize = 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(theme.textPrimary)
        }
    private val resultDetail =
        TextView(activity).apply {
            textSize = 13f
            setTextColor(theme.textSecondary)
            setPadding(0, rows.dip(4), 0, rows.dip(12))
        }
    private val trashButton =
        rows.filledButton("Move duplicates to trash", ::confirmTrash).apply {
            layoutParams =
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
        }
    private val resultsCard =
        rows.card {
            visibility = View.GONE
            addView(resultHeadline)
            addView(resultDetail)
            addView(keepField.view)
            addView(trashButton)
        }

    fun show() {
        page.add(rows.header("Scan options"))
        page.add(
            rows.card {
                addView(sourceField.view)
                addView(limitField.view)
                addView(thresholdField.view)
            }
        )
        page.add(scanButton)
        page.add(rescanButton)
        page.add(cancelButton)
        page.add(
            progress,
            LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                .apply { setMargins(rows.dip(16), rows.dip(8), rows.dip(16), 0) },
        )
        page.add(progressLabel)
        page.add(resultsCard)

        session.attach(::render)
        page.show(TITLE, account.accountName) { session.detach() }
    }

    private fun pickSource() {
        picker.pick("Which photos", session.source) { picked ->
            session.setSource(picked)
            rows.setDropdownValue(sourceField, LABELS.describe(picked))
        }
    }

    private fun pickLimit() {
        val presets = CompareLimit.PRESETS
        val labels = (presets.map { it.label } + "Custom…").toTypedArray()
        val selected = presets.indexOf(settings.limit).let { if (it >= 0) it else labels.lastIndex }
        Dialogs.builder(activity)
            .setTitle("Compare")
            .setSingleChoiceItems(labels, selected) { dialog, which ->
                dialog.dismiss()
                if (which < presets.size) {
                    updateSettings(settings.copy(limit = presets[which]))
                } else {
                    editCustomLimit()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun editCustomLimit() {
        val density = activity.resources.displayMetrics.density
        val current =
            when (val limit = settings.limit) {
                is CompareLimit.Top -> limit.count.toString()
                CompareLimit.All -> ""
            }
        val field = ToolkitWidgets.field(activity, density, theme, "e.g. 2500")
        field.input.inputType = InputType.TYPE_CLASS_NUMBER
        field.input.setText(current)
        val pad = (DIALOG_PAD_DP * density).toInt()
        val content =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad / 2, pad, 0)
                addView(field.view)
            }
        Dialogs.builder(activity)
            .setTitle("Custom photo limit")
            .setMessage(
                "Compare the N largest photos (${CompareLimit.MIN_CUSTOM}–${CompareLimit.MAX_CUSTOM})."
            )
            .setView(content)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                updateSettings(settings.copy(limit = CompareLimit.parse(field.input.text?.toString())))
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun pickThreshold() {
        val presets = SimilarityPreset.values()
        val labels = (presets.map { it.label } + "Custom…").toTypedArray()
        val selected =
            presets.indexOfFirst { it.threshold == settings.threshold }.let {
                if (it >= 0) it else labels.lastIndex
            }
        Dialogs.builder(activity)
            .setTitle("Similarity")
            .setSingleChoiceItems(labels, selected) { dialog, which ->
                dialog.dismiss()
                if (which < presets.size) {
                    updateSettings(settings.copy(threshold = presets[which].threshold))
                } else {
                    editCustomThreshold()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun editCustomThreshold() {
        val density = activity.resources.displayMetrics.density
        val field = ToolkitWidgets.field(activity, density, theme, "0.95")
        field.input.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        field.input.setText(settings.threshold.toString())
        val pad = (DIALOG_PAD_DP * density).toInt()
        val content =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad / 2, pad, 0)
                addView(field.view)
            }
        Dialogs.builder(activity)
            .setTitle("Custom similarity threshold")
            .setMessage("From 0 to 1: how alike two photos must be to count as duplicates.")
            .setView(content)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                updateSettings(
                    settings.copy(
                        threshold = SimilarityThreshold.parse(field.input.text?.toString())
                    )
                )
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun pickKeep() {
        val choices = KeepRule.values()
        rows.showRadioDialog(
            title = "Keep",
            choices = choices.map { RadioChoice(it.label, it.explanation) },
            selectedIndex = settings.keep.ordinal,
        ) { which ->
            val nextKeep = choices[which]
            settings = settings.copy(keep = nextKeep)
            prefs.save(settings)
            rows.setDropdownValue(keepField, nextKeep.label, nextKeep.explanation)
            session.reapplyKeep(nextKeep)
        }
    }

    private fun updateSettings(changed: DedupSettings) {
        settings = changed
        prefs.save(changed)
        rows.setDropdownValue(limitField, changed.limit.label)
        rows.setDropdownValue(thresholdField, SimilarityPreset.describe(changed.threshold))
        rows.setDropdownValue(keepField, changed.keep.label, changed.keep.explanation)
        session.markStale()
    }

    private fun render(state: ScanState) {
        when (state) {
            ScanState.Idle -> {
                scanButton.visibility = View.VISIBLE
                scanButton.text = "Find duplicates"
                rows.setButtonEnabled(scanButton, true)
                rescanButton.visibility = View.GONE
                cancelButton.visibility = View.GONE
                progress.visibility = View.GONE
                progressLabel.visibility = View.GONE
                resultsCard.visibility = View.GONE
            }
            is ScanState.Scanning -> {
                scanButton.visibility = View.GONE
                rescanButton.visibility = View.GONE
                cancelButton.visibility = View.VISIBLE
                progress.visibility = View.VISIBLE
                if (state.total > 0) {
                    progress.isIndeterminate = false
                    progress.max = state.total
                    progress.progress = state.done
                    progressLabel.text = "Comparing ${state.done} / ${state.total} photos…"
                } else {
                    progress.isIndeterminate = true
                    progressLabel.text = "Loading photo list…"
                }
                progressLabel.visibility = View.VISIBLE
                resultsCard.visibility = View.GONE
            }
            is ScanState.Done -> {
                val hasDups = state.plan.duplicates.isNotEmpty()
                if (state.stale || !hasDups) {
                    scanButton.visibility = View.VISIBLE
                    scanButton.text = if (state.stale) "Find duplicates" else "Scan again"
                    rows.setButtonEnabled(scanButton, true)
                    rescanButton.visibility = View.GONE
                } else {
                    scanButton.visibility = View.GONE
                    rescanButton.visibility = View.VISIBLE
                }
                cancelButton.visibility = View.GONE
                progress.visibility = View.GONE
                progressLabel.visibility = View.GONE

                resultsCard.visibility = View.VISIBLE
                resultHeadline.text = DedupText.headline(state.plan)
                val baseDetail = DedupText.detail(state.plan, state.compared, state.totalAvailable)
                resultDetail.text =
                    if (state.stale) {
                        "$baseDetail\nScan options changed — tap Find duplicates to re-scan."
                    } else {
                        baseDetail
                    }
                val dupCount = state.plan.duplicates.size
                if (dupCount > 0) {
                    keepField.view.visibility = View.VISIBLE
                    trashButton.visibility = View.VISIBLE
                    trashButton.text = "Move $dupCount duplicates to trash"
                    rows.setButtonEnabled(trashButton, !state.stale && !session.trashing.get())
                } else {
                    keepField.view.visibility = View.GONE
                    trashButton.visibility = View.GONE
                }
            }
        }
    }

    private fun confirmTrash() {
        val current = session.state as? ScanState.Done ?: return
        val plan = current.plan
        when {
            plan.groups.isEmpty() -> toast("No duplicates to trash")
            session.trashing.get() -> toast("Still moving duplicates to trash")
            else ->
                Dialogs.builder(activity)
                    .setTitle("Trash ${plan.duplicates.size} duplicates?")
                    .setMessage(
                        "Each of the ${plan.groups.size} groups keeps one copy. " +
                            "${settings.keep.description}.\n\nYou can " +
                            "restore the others from the Photos trash until it is emptied."
                    )
                    .setPositiveButton("Move to trash") { _, _ ->
                        session.trash(activity, account, plan, settings)
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
        }
    }

    private fun toast(message: String) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val TITLE = "Find duplicates"
        private const val DIALOG_PAD_DP = 20

        private val LABELS =
            SourceLabels(
                everything = "All photos",
                album = "One album…",
                folder = "Backed-up photos from a phone folder…",
            )
    }
}

/** The words the Find duplicates page sums its results up in. */
internal object DedupText {
    @JvmStatic
    fun headline(plan: DedupPlan): String =
        if (plan.groups.isEmpty()) {
            "No duplicates found"
        } else {
            "${plan.duplicates.size} duplicates in ${plan.groups.size} groups"
        }

    @JvmStatic
    fun detail(plan: DedupPlan, compared: Int, totalAvailable: Int): String {
        val scope =
            if (compared >= totalAvailable) {
                "All $compared photos compared"
            } else {
                "$compared of $totalAvailable largest photos compared"
            }
        return if (plan.groups.isEmpty()) {
            scope
        } else {
            "${ExportText.formatBytes(plan.reclaimableBytes)} of storage · $scope"
        }
    }

    @JvmStatic
    fun trashed(accepted: Int, requested: Int): String =
        if (accepted == requested) {
            "Moved $accepted duplicates to the Photos trash"
        } else {
            "Moved $accepted of $requested duplicates to the Photos trash; try again for the rest"
        }
}
