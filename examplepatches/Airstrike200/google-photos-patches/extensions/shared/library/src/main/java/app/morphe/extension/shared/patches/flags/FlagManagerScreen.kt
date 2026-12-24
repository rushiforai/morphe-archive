@file:Suppress("MagicNumber") // layout: dp paddings, text sizes and the list's share of the screen

package app.morphe.extension.shared.patches.flags

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.patches.toolkit.TextWatchers
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs

private sealed interface ScreenState {
    data object Loading : ScreenState

    data class Ready(val snapshot: FlagSnapshot) : ScreenState
}

private data class MenuOption(val label: String, val action: () -> Unit)

/** The flag manager: a searchable list of curated and custom flags in a plain dialog. */
internal class FlagManagerScreen(private val activity: Activity) {
    private val theme = Theme.get(activity)
    private val density = activity.resources.displayMetrics.density
    private val adapter = FlagAdapter(activity, theme)
    private val status = TextView(activity)
    private var state: ScreenState = ScreenState.Loading
    private var query = ""
    private val dialog: AlertDialog = build()

    fun show() {
        dialog.show()
        DialogSupport.openDialog = dialog
        reload()
    }

    private fun build(): AlertDialog {
        val dialog =
            Dialogs.builder(activity)
                .setTitle("Photos flags")
                .setView(content())
                .setNegativeButton("Close", null)
                .setNeutralButton("More", null)
                .setPositiveButton("Apply and restart") { _, _ -> restart() }
                .create()
        dialog.setOnShowListener {
            // Set here so More opens its menu without closing the manager.
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener { showOptions() }
        }
        dialog.setOnDismissListener {
            if (DialogSupport.openDialog === dialog) {
                DialogSupport.openDialog = null
            }
        }
        return dialog
    }

    private fun content(): View {
        val side = (20 * density).toInt()
        val search: Pair<View, EditText> =
            NativeWidgets.textField(activity, "Search flags")
                ?: EditText(activity).let {
                    it.hint = "Search flags"
                    it to it
                }
        search.second.setSingleLine()
        search.second.addTextChangedListener(TextWatchers.debounced({ query = it }, { refresh() }))
        status.textSize = 12f
        status.setTextColor(theme.textSecondary)
        status.setPadding(0, (8 * density).toInt(), 0, (4 * density).toInt())
        val list =
            ListView(activity).apply {
                adapter = this@FlagManagerScreen.adapter
                divider = null
                setOnItemClickListener { _, _, position, _ -> flagAt(position)?.let { onTap(it) } }
                setOnItemLongClickListener { _, _, position, _ -> onLongTap(flagAt(position)) }
            }
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(side, side / 2, side, 0)
            addView(search.first)
            addView(status)
            val height = (activity.resources.displayMetrics.heightPixels * 0.55f).toInt()
            addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height))
        }
    }

    private fun reload() {
        state = ScreenState.Loading
        status.text = "Loading flags…"
        FlagStore.async({ FlagStore.load(activity) }) { snapshot ->
            state = ScreenState.Ready(snapshot)
            refresh()
        }
    }

    private fun refresh() {
        val snapshot = readySnapshot() ?: return
        val shown = FlagList.shown(snapshot, query)
        adapter.rows = FlagList.rows(shown)
        status.text = FlagList.status(snapshot, shown.size, query)
    }

    private fun readySnapshot(): FlagSnapshot? = (state as? ScreenState.Ready)?.snapshot

    private fun flagAt(position: Int): FlagItem? =
        (adapter.getItem(position) as? FlagRow.Flag)?.item

    private fun onTap(item: FlagItem) {
        val toggled = (item.value as? FlagValue.Bool)?.let { FlagValue.Bool(!it.value) }
        if (toggled == null) {
            FlagDialogs.editValue(activity, item) { save(listOf(it)) }
        } else {
            save(listOf(FlagEntry(item.key, toggled)))
        }
    }

    private fun onLongTap(item: FlagItem?): Boolean {
        val custom = item as? FlagItem.Custom ?: return false
        removeCustom(setOf(custom.key), "Remove ${custom.key}?")
        return true
    }

    private fun save(entries: List<FlagEntry>) {
        val snapshot = readySnapshot() ?: return
        FlagStore.write(activity, entries)
        state = ScreenState.Ready(snapshot.with(entries))
        refresh()
    }

    private fun showOptions() {
        val snapshot = readySnapshot() ?: return
        val options =
            listOfNotNull(
                MenuOption("Add custom flag") {
                    FlagDialogs.addCustom(activity) {
                        FlagStore.write(activity, listOf(it))
                        reload()
                    }
                },
                MenuOption("Turn on all listed") { switchAll(FlagSwitch.ON) },
                MenuOption("Turn off all listed") { switchAll(FlagSwitch.OFF) },
                MenuOption("Load recommended presets") {
                    FlagDialogs.presets(activity) { reload() }
                },
                MenuOption("Import from file") { FlagFiles.importFile(activity) { reload() } },
                MenuOption("Paste flags") { FlagDialogs.paste(activity) { reload() } },
                MenuOption("Export to file") { FlagFiles.exportFile(activity) },
                MenuOption("Copy all to clipboard") { FlagFiles.copyToClipboard(activity) },
                MenuOption("Share") { FlagFiles.share(activity) },
                snapshot.customKeys
                    .takeIf { it.isNotEmpty() }
                    ?.let { keys ->
                        MenuOption("Remove all custom flags") {
                            removeCustom(keys, "Remove ${keys.size} custom flags?")
                        }
                    },
            )
        Dialogs.builder(activity)
            .setItems(options.map { it.label }.toTypedArray()) { _, which ->
                options[which].action()
            }
            .show()
    }

    private fun switchAll(to: FlagSwitch) {
        val snapshot = readySnapshot() ?: return
        val entries = FlagList.shown(snapshot, query).mapNotNull { FlagList.switched(it, to) }
        if (entries.isEmpty()) {
            Toast.makeText(activity, "No listed flag can be switched", Toast.LENGTH_SHORT).show()
            return
        }
        val verb =
            when (to) {
                FlagSwitch.ON -> "Turn on"
                FlagSwitch.OFF -> "Turn off"
            }
        val scope = if (query.isBlank()) "every listed flag" else "the flags matching \"$query\""
        DialogSupport.confirm(
                activity,
                ConfirmRequest(
                    title = "$verb ${entries.size} flags?",
                    actionText = verb,
                    onAction = { save(entries) },
                    body = DialogBody.Message("This changes $scope."),
                ),
            )
            .show()
    }

    private fun removeCustom(keys: Set<String>, title: String) {
        DialogSupport.confirm(
                activity,
                ConfirmRequest(
                    title = title,
                    actionText = "Remove",
                    onAction = {
                        FlagStore.async({ FlagStore.removeCustom(activity, keys) }) { reload() }
                    },
                    body = DialogBody.Message("They go back to Photos' own values."),
                    tone = ActionTone.DESTRUCTIVE,
                ),
            )
            .show()
    }

    private fun restart() {
        FlagStore.async({ FlagStore.prepareRestart(activity) }) { Utils.restartApp(activity) }
    }
}

private data class FlagRowView(
    val root: LinearLayout,
    val title: TextView,
    val summary: TextView,
    val toggle: CompoundButton,
)

private class FlagAdapter(private val activity: Activity, private val theme: Theme) :
    BaseAdapter() {
    private val density = activity.resources.displayMetrics.density

    var rows: List<FlagRow> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getCount(): Int = rows.size

    override fun getItem(position: Int): FlagRow = rows[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getViewTypeCount(): Int = 2

    override fun getItemViewType(position: Int): Int =
        if (rows[position] is FlagRow.Header) TYPE_HEADER else TYPE_FLAG

    override fun areAllItemsEnabled(): Boolean = false

    override fun isEnabled(position: Int): Boolean = rows[position] is FlagRow.Flag

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
        when (val row = rows[position]) {
            is FlagRow.Header -> header(convertView).apply { text = row.title }
            is FlagRow.Flag -> flagRow(convertView).also { bind(it, row.item) }.root
        }

    private fun header(recycled: View?): TextView =
        recycled as? TextView
            ?: TextView(activity).apply {
                textSize = 13f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(theme.primary)
                setPadding(0, (16 * density).toInt(), 0, (4 * density).toInt())
            }

    private fun flagRow(recycled: View?): FlagRowView =
        recycled?.tag as? FlagRowView
            ?: run {
                val title =
                    TextView(activity).apply {
                        textSize = 15f
                        maxLines = 2
                        setTextColor(theme.textPrimary)
                    }
                val summary =
                    TextView(activity).apply {
                        textSize = 12.5f
                        setSingleLine()
                        ellipsize = TextUtils.TruncateAt.END
                        setTextColor(theme.textSecondary)
                    }
                val text =
                    LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(title)
                        addView(summary)
                    }
                // Display only: the row's click toggles, so the switch must not take the touch.
                val toggle =
                    (NativeWidgets.switch(activity, "") ?: Switch(activity)).apply {
                        isClickable = false
                        isFocusable = false
                    }
                val root =
                    LinearLayout(activity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(0, (10 * density).toInt(), 0, (10 * density).toInt())
                        layoutParams =
                            AbsListView.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                            )
                        addView(
                            text,
                            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                        )
                        addView(toggle)
                    }
                FlagRowView(root, title, summary, toggle).also { root.tag = it }
            }

    private fun bind(view: FlagRowView, item: FlagItem) {
        view.title.text = item.title
        view.summary.text = FlagList.summary(item)
        val value = item.value as? FlagValue.Bool
        view.toggle.visibility = if (value == null) View.GONE else View.VISIBLE
        view.toggle.isChecked = value?.value == true
        view.toggle.jumpDrawablesToCurrentState()
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_FLAG = 1
    }
}
