package app.morphe.extension.shared.patches.toolkit

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme

/** The text field the toolkit's dialogs ask with. */
internal object ToolkitWidgets {
    private const val GAP_DP = 6

    /** A text input and the view to add for it, which is Photos' outlined field when it has one. */
    data class TextField(val view: View, val input: EditText)

    @JvmStatic
    fun field(activity: Activity, density: Float, theme: Theme, hint: String): TextField {
        val (view, input) =
            NativeWidgets.textField(activity, hint)
                ?: EditText(activity).let { plain ->
                    plain.hint = hint
                    plain.setTextColor(theme.textPrimary)
                    plain.setHintTextColor(theme.textSecondary)
                    plain to plain
                }
        view.layoutParams =
            LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                .apply { bottomMargin = (GAP_DP * density).toInt() }
        return TextField(view, input)
    }
}
