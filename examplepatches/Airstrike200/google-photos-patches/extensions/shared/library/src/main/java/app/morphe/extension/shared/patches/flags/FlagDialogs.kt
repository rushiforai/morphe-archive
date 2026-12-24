@file:Suppress("MagicNumber") // layout: dp paddings and line counts

package app.morphe.extension.shared.patches.flags

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipboardManager
import android.content.Context
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.ui.Dialogs

/** The flag manager's small dialogs: edit, add, paste and presets. */
internal object FlagDialogs {
    /** Asks for a new value of [item] and hands the typed entry to [onSaved]. */
    fun editValue(activity: Activity, item: FlagItem, onSaved: (FlagEntry) -> Unit) {
        val (field, input) = textField(activity, "${item.value.kind.label} value")
        input.setText(item.value.display)
        DialogSupport.confirm(
                activity,
                ConfirmRequest(
                    title = item.title,
                    actionText = "Save",
                    onAction = {
                        input.text
                            .toString()
                            .trim()
                            .takeIf { it.isNotEmpty() }
                            ?.let {
                                onSaved(FlagEntry(item.key, item.value.kind.parse(it)))
                            }
                    },
                    body = DialogBody.Custom(column(activity, field)),
                ),
            )
            .show()
    }

    /** Asks for a flag id, type and value and hands the entry to [onSaved]. */
    fun addCustom(activity: Activity, onSaved: (FlagEntry) -> Unit) {
        val kinds = ValueKind.entries.associateBy { View.generateViewId() }
        val types =
            RadioGroup(activity).apply {
                orientation = RadioGroup.HORIZONTAL
                kinds.forEach { (id, kind) ->
                    addView(
                        RadioButton(activity).apply {
                            this.id = id
                            text = kind.label
                        }
                    )
                }
                check(kinds.keys.first())
            }
        val (keyField, keyInput) = textField(activity, "Flag id, e.g. 45705305")
        val (valueField, valueInput) = textField(activity, "Value")
        valueInput.setText("true")
        DialogSupport.confirm(
                activity,
                ConfirmRequest(
                    title = "Add custom flag",
                    actionText = "Save",
                    onAction = {
                        val key = keyInput.text.toString().trim()
                        val value = valueInput.text.toString().trim()
                        val kind = kinds[types.checkedRadioButtonId]
                        if (key.isNotEmpty() && value.isNotEmpty() && kind != null) {
                            onSaved(FlagEntry(key, kind.parse(value)))
                        }
                    },
                    body = DialogBody.Custom(column(activity, types, keyField, valueField)),
                ),
            )
            .show()
    }

    /** Takes pasted `key=value` lines, JSON or Phenotype XML and imports them. */
    fun paste(activity: Activity, onDone: Runnable) {
        val (field, input) = textField(activity, "45705305=true")
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        input.minLines = 4
        input.maxLines = 10
        input.gravity = Gravity.TOP or Gravity.START
        val dialog =
            Dialogs.builder(activity)
                .setTitle("Paste flags")
                .setMessage("Key=value lines, a JSON object or Phenotype XML.")
                .setView(column(activity, field))
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton("Paste clipboard", null)
                .setPositiveButton("Import") { _, _ ->
                    input.text
                        .toString()
                        .trim()
                        .takeIf { it.isNotEmpty() }
                        ?.let {
                            FlagFiles.importText(activity, it, onDone)
                        }
                }
                .create()
        dialog.setOnShowListener {
            // Set here so the button pastes without closing the dialog.
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener {
                val text = clipboardText(activity)
                if (text == null) {
                    Toast.makeText(activity, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                } else {
                    input.setText(text)
                }
            }
        }
        dialog.show()
    }

    /** Offers to write every curated flag's default; [onComplete] runs once they are saved. */
    fun presets(activity: Activity, onComplete: Runnable?) {
        val count = PhotoFlagsRegistry.CURATED_FLAGS.size
        DialogSupport.confirm(
                activity,
                ConfirmRequest(
                    title = "Load recommended presets",
                    actionText = "Load",
                    onAction = {
                        FlagStore.async({ FlagStore.loadPresets(activity) }) {
                            onComplete?.run()
                            Toast.makeText(
                                    activity,
                                    "Loaded $count presets. Restart Photos to apply.",
                                    Toast.LENGTH_LONG,
                                )
                                .show()
                        }
                    },
                    body =
                        DialogBody.Message(
                            "Turns on all $count curated Morphe flags. Restart Photos afterwards " +
                                "to apply them."
                        ),
                ),
            )
            .show()
    }

    private fun clipboardText(activity: Activity): CharSequence? {
        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
        return clip?.getItemAt(0)?.text?.takeIf { it.isNotEmpty() }
    }

    private fun textField(activity: Activity, hint: String): Pair<View, EditText> =
        NativeWidgets.textField(activity, hint)
            ?: EditText(activity).let {
                it.hint = hint
                it to it
            }

    private fun column(activity: Activity, vararg views: View): LinearLayout =
        LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val side = (20 * resources.displayMetrics.density).toInt()
            setPadding(side, side / 2, side, 0)
            views.forEach { addView(it) }
        }
}
