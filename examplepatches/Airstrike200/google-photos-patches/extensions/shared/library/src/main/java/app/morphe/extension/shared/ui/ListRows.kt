@file:Suppress("MagicNumber") // layout: dp and text sizes

package app.morphe.extension.shared.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CompoundButton
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.patches.toolkit.NativeWidgets
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme

/** A list row and the view showing its summary, which changes when the value it shows does. */
data class ListRow(val view: LinearLayout, val summary: TextView)

/** An idiomatic Material-style dropdown field: label, current value, and trailing chevron. */
data class DropdownField(val view: LinearLayout, val value: TextView, val helper: TextView)

/** One option in a two-line radio picker dialog: bold title and smaller secondary description. */
data class RadioChoice(val title: String, val description: String = "")

/** The plain list and form widgets Morphe's pages are made of. */
class ListRows(private val context: Context, private val theme: Theme) {
    private val density = context.resources.displayMetrics.density
    private val side = dip(16)

    fun header(title: String): TextView =
        TextView(context).apply {
            text = title
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(theme.primary)
            setPadding(side, dip(20), side, dip(8))
        }

    /** A page's top bar: Photos' back arrow, the title, and an optional line under it. */
    fun topBar(title: String, subtitle: String?, onBack: () -> Unit): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dip(64)
            setPadding(dip(4), dip(8), side, dip(12))
            addView(
                ImageButton(context).apply {
                    setImageDrawable(
                        PhenotypeFlagManager.getStockDrawable(context, BACK_ICON, theme.textPrimary)
                    )
                    background = themeDrawable(android.R.attr.selectableItemBackgroundBorderless)
                    contentDescription = "Navigate up"
                    setOnClickListener { onBack() }
                },
                LinearLayout.LayoutParams(dip(48), dip(48)),
            )
            addView(
                LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dip(12), 0, 0, 0)
                    addView(
                        TextView(context).apply {
                            text = title
                            textSize = 22f
                            setTextColor(theme.textPrimary)
                        }
                    )
                    if (!subtitle.isNullOrEmpty()) {
                        addView(
                            TextView(context).apply {
                                text = subtitle
                                textSize = 14f
                                setTextColor(theme.textSecondary)
                            }
                        )
                    }
                }
            )
        }

    /** A rounded tonal card container with standard horizontal margins. */
    fun card(build: LinearLayout.() -> Unit): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBox(theme.surfaceContainer, theme.cardBorder, 16, 1)
            setPadding(dip(16), dip(14), dip(16), dip(14))
            layoutParams =
                LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    )
                    .apply { setMargins(side, dip(4), side, dip(8)) }
            build()
        }

    /**
     * An idiomatic outlined dropdown field: caption label, bold selected value, trailing chevron,
     * and an optional helper line underneath.
     */
    fun dropdown(
        label: String,
        value: String,
        helperText: String = "",
        onClick: () -> Unit,
    ): DropdownField {
        val valueView =
            TextView(context).apply {
                text = value
                textSize = 15f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                setTextColor(theme.textPrimary)
            }
        val helperView =
            TextView(context).apply {
                text = helperText
                textSize = 12f
                setTextColor(theme.textSecondary)
                setPadding(dip(4), dip(4), dip(4), 0)
                visibility = if (helperText.isEmpty()) View.GONE else View.VISIBLE
            }
        val chevron =
            PhenotypeFlagManager.getStockDrawable(context, DROPDOWN_ICON, theme.textSecondary)?.let {
                drawable ->
                ImageView(context).apply {
                    setImageDrawable(drawable)
                    layoutParams = LinearLayout.LayoutParams(dip(24), dip(24))
                }
            }
                ?: TextView(context).apply {
                    text = "▾"
                    textSize = 18f
                    setTextColor(theme.textSecondary)
                    setPadding(dip(8), 0, dip(2), 0)
                }
        val box =
            LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dip(52)
                setPadding(dip(14), dip(10), dip(12), dip(10))
                background = rippleBox(theme.card, theme.outline, 12, 1)
                addView(
                    LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(
                            TextView(context).apply {
                                text = label
                                textSize = 12f
                                setTextColor(theme.textSecondary)
                            }
                        )
                        addView(valueView)
                    },
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                )
                addView(chevron)
                setOnClickListener { onClick() }
            }
        val container =
            LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams =
                    LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                        )
                        .apply { bottomMargin = dip(10) }
                addView(box)
                addView(helperView)
            }
        return DropdownField(container, valueView, helperView)
    }

    fun setDropdownValue(field: DropdownField, value: String, helper: String? = null) {
        field.value.text = value
        if (helper != null) {
            field.helper.text = helper
            field.helper.visibility = if (helper.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    /**
     * Shows a clean two-line single-choice dialog: each option has a radio button, bold title,
     * and smaller secondary description row so long explanations never cram or clip.
     */
    fun showRadioDialog(
        title: String,
        choices: List<RadioChoice>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit,
    ) {
        val list =
            LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dip(8), dip(8), dip(8), dip(4))
            }
        val dialog =
            Dialogs.builder(context)
                .setTitle(title)
                .setView(ScrollView(context).apply { addView(list) })
                .setNegativeButton(android.R.string.cancel, null)
                .create()
        choices.forEachIndexed { index, choice ->
            val radio =
                RadioButton(context).apply {
                    isChecked = index == selectedIndex
                    isClickable = false
                    isFocusable = false
                }
            val texts =
                LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dip(10), 0, 0, 0)
                    addView(
                        TextView(context).apply {
                            text = choice.title
                            textSize = 15f
                            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                            setTextColor(theme.textPrimary)
                        }
                    )
                    if (choice.description.isNotEmpty()) {
                        addView(
                            TextView(context).apply {
                                text = choice.description
                                textSize = 12.5f
                                setTextColor(theme.textSecondary)
                                setPadding(0, dip(2), 0, 0)
                            }
                        )
                    }
                }
            val row =
                LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dip(14), dip(10), dip(16), dip(10))
                    background = themeDrawable(android.R.attr.selectableItemBackground)
                    addView(radio)
                    addView(
                        texts,
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                    )
                    setOnClickListener {
                        dialog.dismiss()
                        onSelect(index)
                    }
                }
            list.addView(row)
        }
        dialog.show()
    }

    /** Full-width Material 3 primary filled button. */
    fun filledButton(label: String, onClick: () -> Unit): Button =
        actionButton(
            label = label,
            nativeStyle = NativeWidgets.ButtonStyle.FILLED,
            bgColor = theme.primary,
            borderColor = theme.primary,
            textColor = theme.onPrimary,
            onClick = onClick,
        )

    /** Full-width Material 3 tonal button (for secondary emphasis actions). */
    fun tonalButton(label: String, onClick: () -> Unit): Button =
        actionButton(
            label = label,
            nativeStyle = NativeWidgets.ButtonStyle.TONAL,
            bgColor = theme.primaryContainer,
            borderColor = theme.primaryContainer,
            textColor = theme.onPrimaryContainer,
            onClick = onClick,
        )

    /** Full-width Material 3 outlined button (e.g. Cancel). */
    fun outlinedButton(label: String, onClick: () -> Unit): Button =
        actionButton(
            label = label,
            nativeStyle = NativeWidgets.ButtonStyle.OUTLINED,
            bgColor = theme.surface,
            borderColor = theme.outline,
            textColor = theme.primary,
            onClick = onClick,
        )

    fun setButtonEnabled(button: Button, enabled: Boolean) {
        button.isEnabled = enabled
        button.alpha = if (enabled) 1f else 0.42f
    }

    /** A compact toggle row with a Material switch inside a card. */
    fun switchRow(
        title: String,
        summary: String,
        checked: Boolean,
        onToggle: (Boolean) -> Unit,
    ): LinearLayout {
        val toggle: CompoundButton =
            (NativeWidgets.switch(context, "") ?: Switch(context)).apply {
                isChecked = checked
                isClickable = false
                isFocusable = false
            }
        val texts =
            LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(
                    TextView(context).apply {
                        text = title
                        textSize = 15f
                        setTextColor(theme.textPrimary)
                    }
                )
                if (summary.isNotEmpty()) {
                    addView(
                        TextView(context).apply {
                            text = summary
                            textSize = 12f
                            setTextColor(theme.textSecondary)
                        }
                    )
                }
            }
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dip(52)
            setPadding(dip(4), dip(8), dip(4), dip(8))
            background = themeDrawable(android.R.attr.selectableItemBackground)
            addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(toggle)
            setOnClickListener {
                val next = !toggle.isChecked
                toggle.isChecked = next
                onToggle(next)
            }
        }
    }

    /** A row that runs [onClick] when tapped, or a plain text row when [onClick] is null. */
    fun row(title: String, summary: String, onClick: (() -> Unit)?): ListRow =
        row(title, summary, null, onClick)

    /** A row with [trailing] (a checkbox, say) at its end. */
    fun row(title: String, summary: String, trailing: View?, onClick: (() -> Unit)?): ListRow {
        val summaryView =
            TextView(context).apply {
                text = summary
                textSize = 14f
                setTextColor(theme.textSecondary)
                visibility = if (summary.isEmpty()) View.GONE else View.VISIBLE
            }
        val texts =
            LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(
                    TextView(context).apply {
                        text = title
                        textSize = 16f
                        setTextColor(theme.textPrimary)
                    }
                )
                addView(summaryView)
            }
        val row =
            LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dip(64)
                setPadding(side, dip(12), side, dip(12))
                addView(
                    texts,
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                )
                trailing?.let(::addView)
                if (onClick != null) {
                    background = themeDrawable(android.R.attr.selectableItemBackground)
                    setOnClickListener { onClick() }
                }
            }
        return ListRow(row, summaryView)
    }

    /** Shows [text] under a row's title, hiding the line when it is empty. */
    fun setSummary(row: ListRow, text: String) {
        row.summary.text = text
        row.summary.visibility = if (text.isEmpty()) View.GONE else View.VISIBLE
    }

    fun themeDrawable(attr: Int): Drawable? =
        TypedValue()
            .takeIf { context.theme.resolveAttribute(attr, it, true) }
            ?.let { context.getDrawable(it.resourceId) }

    fun dip(value: Int): Int = (value * density).toInt()

    private fun actionButton(
        label: String,
        nativeStyle: NativeWidgets.ButtonStyle,
        bgColor: Int,
        borderColor: Int,
        textColor: Int,
        onClick: () -> Unit,
    ): Button =
        (NativeWidgets.button(context, label, nativeStyle)
                ?: Button(context).apply {
                    text = label
                    isAllCaps = false
                    textSize = 15f
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    setTextColor(textColor)
                    background = rippleBox(bgColor, borderColor, 24, 1)
                })
            .apply {
                minimumHeight = dip(48)
                layoutParams =
                    LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                        )
                        .apply { setMargins(side, dip(8), side, dip(4)) }
                setOnClickListener { onClick() }
            }

    private fun roundedBox(fillColor: Int, strokeColor: Int, radiusDp: Int, strokeDp: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dip(radiusDp).toFloat()
            setColor(fillColor)
            setStroke(dip(strokeDp), strokeColor)
        }

    private fun rippleBox(fillColor: Int, strokeColor: Int, radiusDp: Int, strokeDp: Int): Drawable =
        RippleDrawable(
            ColorStateList.valueOf(theme.primaryContainer),
            roundedBox(fillColor, strokeColor, radiusDp, strokeDp),
            null,
        )
}

private const val BACK_ICON = "quantum_gm_ic_arrow_back_vd_theme_24"
private const val DROPDOWN_ICON = "quantum_gm_ic_arrow_drop_down_vd_theme_24"
