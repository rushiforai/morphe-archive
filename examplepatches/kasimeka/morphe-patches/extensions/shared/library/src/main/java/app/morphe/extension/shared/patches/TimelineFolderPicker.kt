@file:Suppress("MagicNumber") // layout: dp sizes and a text scale

package app.morphe.extension.shared.patches

import android.app.Activity
import android.content.Context
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.TimelineMode.HIDE_SELECTED
import app.morphe.extension.shared.patches.TimelineMode.SHOW_SELECTED
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.ui.Dialogs

/**
 * The timeline folder dialog: a mode, the hide-mode baseline, and one checkbox per folder. Its
 * views are built in the dialog's own themed context so their colours match its background.
 */
internal class TimelineFolderPicker(
    private val activity: Activity,
    folders: List<DeviceFolder>,
    private val initial: TimelineConfig,
) {
    private val builder = Dialogs.builder(activity)
    private val ui: Context = builder.context
    private val density = ui.resources.displayMetrics.density
    private val secondaryText = themeColour(android.R.attr.textColorSecondary)
    private var config = initial

    private val showButton = radio("Show selected")
    private val hideButton = radio("Hide selected")
    private val description = smallText()
    private val autoShowSwitch: CompoundButton =
        NativeWidgets.switch(ui, AUTO_SHOW_LABEL) ?: Switch(ui).apply { text = AUTO_SHOW_LABEL }
    private val caption = smallText()
    private val rows = folders.map { it to folderRow(it) }

    fun show() {
        builder
            .setTitle("Customize timeline folders")
            .setView(content())
            .setPositiveButton("Apply & restart") { _, _ -> apply() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun content(): View {
        val modes =
            RadioGroup(ui).apply {
                orientation = RadioGroup.HORIZONTAL
                addView(showButton)
                addView(hideButton)
            }
        modes.check(if (config.isExcludeMode) hideButton.id else showButton.id)
        modes.setOnCheckedChangeListener { _, checkedId ->
            val isHide = checkedId == hideButton.id
            update(config.copy(mode = if (isHide) HIDE_SELECTED else SHOW_SELECTED))
        }

        autoShowSwitch.isChecked = config.isAutoShowAll
        autoShowSwitch.setOnCheckedChangeListener { _, isChecked ->
            val baseline = if (isChecked) HideBaseline.ALL_FOLDERS else HideBaseline.STOCK_DEFAULTS
            update(config.copy(hideBaseline = baseline))
        }

        val list = LinearLayout(ui).apply { orientation = LinearLayout.VERTICAL }
        rows.forEach { (_, box) -> list.addView(box) }
        val scroll = ScrollView(ui)
        scroll.addView(list)

        val root = LinearLayout(ui).apply { orientation = LinearLayout.VERTICAL }
        root.setPadding(dpToPx(24), dpToPx(8), dpToPx(24), 0)
        root.addView(modes)
        root.addView(description, margins(top = 8))
        root.addView(autoShowSwitch, margins(top = 8))
        root.addView(caption, margins(top = 12))
        root.addView(
            scroll,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(320)),
        )
        sync()
        return root
    }

    private fun update(next: TimelineConfig) {
        config = next
        sync()
    }

    private fun sync() {
        description.text = modeDescription(config)
        autoShowSwitch.visibility = if (config.isExcludeMode) View.VISIBLE else View.GONE
        // A box's listener writes the same membership back, so this does not change config.
        rows.forEach { (folder, box) -> box.isChecked = folder.bucketId in config.activeBuckets }
        caption.text = selectionCaption(config)
    }

    private fun apply() {
        val chosen = config
        if (chosen == initial) return
        Toast.makeText(activity, "Timeline folders updated. Restarting Photos…", Toast.LENGTH_SHORT)
            .show()
        Utils.runOnBackgroundThread {
            TimelineFilterSettings.save(activity, chosen)
            TimelineGridCache.rebuild(activity, chosen)
            activity.runOnUiThread { Utils.restartApp(activity) }
        }
    }

    private fun folderRow(folder: DeviceFolder): CheckBox {
        val label = SpannableStringBuilder(folder.displayName).append('\n')
        val start = label.length
        label.append(folderSummary(folder))
        label.setSpan(
            RelativeSizeSpan(0.85f),
            start,
            label.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        label.setSpan(
            ForegroundColorSpan(secondaryText),
            start,
            label.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        return CheckBox(ui).apply {
            text = label
            setPadding(paddingLeft, dpToPx(10), paddingRight, dpToPx(10))
            setOnCheckedChangeListener { _, isChecked ->
                val id = folder.bucketId
                config = if (isChecked) config.checking(id) else config.unchecking(id)
                caption.text = selectionCaption(config)
            }
        }
    }

    private fun radio(label: String): RadioButton =
        RadioButton(ui).apply {
            id = View.generateViewId()
            text = label
        }

    private fun smallText(): TextView =
        TextView(ui).apply { setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Small) }

    private fun themeColour(attr: Int): Int {
        val attributes = ui.obtainStyledAttributes(intArrayOf(attr))
        val colour = attributes.getColor(0, 0)
        attributes.recycle()
        return colour
    }

    private fun margins(top: Int): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            .apply { topMargin = dpToPx(top) }

    private fun dpToPx(value: Int): Int = (value * density).toInt()

    private companion object {
        const val AUTO_SHOW_LABEL = "Auto-show all unbacked folders"
    }
}
