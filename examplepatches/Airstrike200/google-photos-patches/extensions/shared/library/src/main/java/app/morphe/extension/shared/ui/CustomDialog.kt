package app.morphe.extension.shared.ui

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.util.Pair
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import app.morphe.extension.shared.settings.MorpheUiPrimitives

/** A native alert dialog with a title, a message or an edit field, and up to three buttons. */
object CustomDialog {
    private const val PADDING_HORIZONTAL_DP = 24
    private const val PADDING_TOP_DP = 8
    private const val MESSAGE_TEXT_SP = 16f

    /**
     * Creates the dialog without showing it. The returned layout holds the message or edit field;
     * callers may add their own views to it. A null button action leaves that button out.
     */
    // The positional parameters are the API the Java callers use.
    @Suppress("LongParameterList")
    @JvmStatic
    fun create(
        context: Context,
        title: CharSequence?,
        message: CharSequence?,
        editText: EditText?,
        okButtonText: CharSequence?,
        onOkClick: Runnable?,
        onCancelClick: Runnable?,
        neutralButtonText: CharSequence?,
        onNeutralClick: Runnable?,
        dismissDialogOnNeutralClick: Boolean,
    ): Pair<Dialog, LinearLayout> {
        val content = contentLayout(context, message, editText)
        val builder = Dialogs.builder(context).setView(content)
        if (!title.isNullOrEmpty()) {
            builder.setTitle(title)
        }
        if (onOkClick != null) {
            builder.setPositiveButton(okButtonText ?: context.getString(android.R.string.ok)) { _, _
                ->
                onOkClick.run()
            }
        }
        if (onCancelClick != null) {
            builder.setNegativeButton(android.R.string.cancel) { _, _ -> onCancelClick.run() }
        }
        val dialog = builder.create()
        if (neutralButtonText != null && onNeutralClick != null) {
            val afterClick =
                if (dismissDialogOnNeutralClick) AfterClick.DISMISS else AfterClick.STAY_OPEN
            addNeutralButton(dialog, neutralButtonText, onNeutralClick, afterClick)
        }
        return Pair(dialog, content)
    }

    private fun addNeutralButton(
        dialog: AlertDialog,
        text: CharSequence,
        onClick: Runnable,
        afterClick: AfterClick,
    ) {
        dialog.setButton(DialogInterface.BUTTON_NEUTRAL, text) { _, _ -> }
        // AlertDialog dismisses on every button click; the listener is replaced once shown so the
        // neutral button can keep the dialog open.
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
                onClick.run()
                when (afterClick) {
                    AfterClick.DISMISS -> dialog.dismiss()
                    AfterClick.STAY_OPEN -> Unit
                }
            }
        }
    }

    private fun contentLayout(
        context: Context,
        message: CharSequence?,
        editText: EditText?,
    ): LinearLayout {
        val density = context.resources.displayMetrics.density
        val horizontal = (PADDING_HORIZONTAL_DP * density).toInt()
        val layout =
            LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(horizontal, (PADDING_TOP_DP * density).toInt(), horizontal, 0)
            }
        when {
            editText != null -> {
                (editText.parent as? ViewGroup)?.removeView(editText)
                layout.addView(editText, matchWidth())
            }
            message != null -> {
                layout.addView(messageView(context, message), matchWidth())
            }
        }
        return layout
    }

    private fun messageView(context: Context, message: CharSequence): ScrollView {
        val text =
            TextView(context).apply {
                this.text = message
                setTextSize(TypedValue.COMPLEX_UNIT_SP, MESSAGE_TEXT_SP)
                setTextColor(MorpheUiPrimitives.Theme.get(context).textPrimary)
                if (message is Spanned) {
                    movementMethod = LinkMovementMethod.getInstance()
                }
            }
        return ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            addView(text)
        }
    }

    private fun matchWidth() =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )

    private enum class AfterClick {
        DISMISS,
        STAY_OPEN,
    }
}
