@file:Suppress("MagicNumber") // layout: dp sizes

package app.morphe.extension.shared.patches.toolkit.source

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.DialogInterface
import android.text.InputType
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import app.morphe.extension.shared.patches.toolkit.ToolkitWidgets
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme
import app.morphe.extension.shared.ui.Dialogs
import java.time.LocalDate

/** The dialogs the filter page asks with. */
internal class FilterDialogs(private val activity: Activity, private val theme: Theme) {
    private val density = activity.resources.displayMetrics.density

    /** A text field: its hint, what is in it, and the keyboard it wants. */
    class Field(val hint: String, val text: String, val inputType: Int = InputType.TYPE_CLASS_TEXT)

    /**
     * Asks for [fields] at once. [onOk] gets the texts and returns what is wrong with them, which
     * keeps the dialog open, or null when they are taken.
     */
    fun ask(
        title: String,
        note: String,
        fields: List<Field>,
        onClear: () -> Unit,
        onOk: (List<String>) -> String?,
    ) {
        val inputs = fields.map(::input)
        val content = column(listOf(note(note)) + inputs.map { it.view })
        show(title, content, onClear) { onOk(inputs.map { it.input.text?.toString().orEmpty() }) }
    }

    /** Asks for a rule on [what], such as "file name". */
    fun askRule(title: String, what: String, current: TextRule, onRule: (TextRule) -> Unit) {
        val input = input(Field("Text to look for", current.text))
        val with = radio("Only items whose $what has it")
        val without = radio("Leave those items out")
        val choice =
            RadioGroup(activity).apply {
                addView(with)
                addView(without)
                check(if (current.without) without.id else with.id)
            }
        val regex =
            CheckBox(activity).apply {
                text = "Regular expression (advanced)"
                setTextColor(theme.textPrimary)
                isChecked = current.regex
            }
        val content =
            column(
                listOf(
                    note("Separate several with a comma; one of them is enough."),
                    input.view,
                    choice,
                    regex,
                )
            )
        show(title, content, { onRule(TextRule.NONE) }) {
            val text = textOf(input.input)
            when {
                text.isEmpty() -> {
                    onRule(TextRule.NONE)
                    null
                }
                regex.isChecked && !FilterInput.isRegex(text) ->
                    "That is not a valid regular expression"
                else -> {
                    onRule(TextRule(text, without.isChecked, regex.isChecked))
                    null
                }
            }
        }
    }

    fun askDay(current: LocalDate?, onDay: (LocalDate?) -> Unit) {
        val shown = current ?: LocalDate.now()
        val dialog =
            DatePickerDialog(
                activity,
                Dialogs.theme(activity),
                { _, year, month, day -> onDay(LocalDate.of(year, month + 1, day)) },
                shown.year,
                shown.monthValue - 1,
                shown.dayOfMonth,
            )
        dialog.setButton(DialogInterface.BUTTON_NEUTRAL, "Any day") { _, _ -> onDay(null) }
        dialog.show()
    }

    fun askAlbums(
        albums: List<PhotosAlbum>,
        current: List<PhotosAlbum>,
        onAlbums: (List<PhotosAlbum>) -> Unit,
    ) {
        val keys = current.mapTo(HashSet()) { it.key }
        val checked = BooleanArray(albums.size) { albums[it].key in keys }
        Dialogs.builder(activity)
            .setTitle("Leave out albums")
            .setMultiChoiceItems(albums.map { it.title }.toTypedArray(), checked) { _, which, on ->
                checked[which] = on
            }
            .setPositiveButton(android.R.string.ok) { _, _ ->
                onAlbums(albums.filterIndexed { index, _ -> checked[index] })
            }
            .setNeutralButton("Clear") { _, _ -> onAlbums(emptyList()) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun show(title: String, content: View, onClear: () -> Unit, onOk: () -> String?) {
        val dialog =
            Dialogs.builder(activity)
                .setTitle(title)
                .setView(ScrollView(activity).apply { addView(content) })
                .setPositiveButton(android.R.string.ok, null)
                .setNeutralButton("Clear") { _, _ -> onClear() }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        // Set after showing: a listener given to the builder closes the dialog whatever it finds.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setOnClickListener {
            val problem = onOk()
            if (problem == null) {
                dialog.dismiss()
            } else {
                Toast.makeText(activity, problem, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun input(field: Field): ToolkitWidgets.TextField =
        ToolkitWidgets.field(activity, density, theme, field.hint).also {
            it.input.inputType = field.inputType
            it.input.setSingleLine(true)
            it.input.setText(field.text)
        }

    private fun radio(label: String): RadioButton =
        RadioButton(activity).apply {
            id = View.generateViewId()
            text = label
            setTextColor(theme.textPrimary)
        }

    private fun note(text: String): TextView =
        TextView(activity).apply {
            this.text = text
            textSize = 14f
            setTextColor(theme.textSecondary)
            setPadding(0, 0, 0, (8 * density).toInt())
        }

    private fun column(views: List<View>): LinearLayout =
        LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val side = (20 * density).toInt()
            setPadding(side, side / 2, side, side / 2)
            views.forEach(::addView)
        }

    private fun textOf(input: EditText): String = input.text?.toString().orEmpty().trim()
}
