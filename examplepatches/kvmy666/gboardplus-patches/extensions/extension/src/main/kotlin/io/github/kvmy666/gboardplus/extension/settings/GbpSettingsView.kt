package io.github.kvmy666.gboardplus.extension.settings

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.glyph.GlyphResolver
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Builds the Gboard+ preference screen as a plain platform view tree.
 *
 * The screen is built entirely from [SettingsSpec]: every row is always visible, with no
 * conditional hiding, so a dependent preference can never become unreachable (C10). Values are
 * read through [GbpPrefs] getters and written through [GbpPrefs] setters; nothing is logged, so a
 * preference value never reaches a log line.
 *
 * The look follows the Compose target with opaque, target-matched colors chosen from
 * `uiMode` (never the host theme attributes, so Gboard's own theme cannot wash the colors out):
 * rounded cards, a leading glyph per row, accent section headers and outlined pills. Icons resolve
 * best-effort through [GlyphResolver]; a missing drawable simply omits the image and never crashes.
 *
 * [create] is shared by the full-install [GbpSettingsActivity] and the mount-mode overlay hosted
 * by [GbpSettingsHost] inside Gboard's own `SettingsActivity`. The root [ScrollView] gets an
 * opaque background and is clickable, so when it is layered on top of the stock settings it
 * blocks touches to the fragment underneath instead of letting taps fall through.
 */
object GbpSettingsView {
    /** Build the settings screen bound to [activity]'s context and resource theme. */
    @JvmStatic
    fun create(activity: Activity): View = Builder(activity).build()

    private class Builder(private val activity: Activity) {
        private val palette: Palette = paletteFor(activity)

        fun build(): View {
            val content = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPaddingRelative(space(12), space(24), space(12), space(32))
            }

            content.addView(
                textView(SettingsSpec.TITLE, 24f, Typeface.BOLD, palette.title).apply {
                    tag = TAG_TITLE
                },
                fullWidth(),
            )
            content.addView(
                textView(SettingsSpec.SUBTITLE, 14f, Typeface.NORMAL, palette.secondary).apply {
                    tag = TAG_SUBTITLE
                    setPaddingRelative(0, space(4), 0, space(12))
                },
                fullWidth(),
            )

            for (section in SettingsSpec.sections) {
                content.addView(
                    textView(section, 14f, Typeface.BOLD, palette.accent).apply {
                        tag = "section:$section"
                        setPaddingRelative(space(4), space(16), 0, space(8))
                    },
                    fullWidth(),
                )
                for (row in SettingsSpec.rowsFor(section)) {
                    when {
                        // One card owns the Text shortcut header and both of its fields.
                        row.key == SHORTCUT_HEADER_KEY -> content.addView(
                            buildShortcutCard(row),
                            rowParams(),
                        )
                        row.key in SHORTCUT_FIELD_KEYS -> Unit
                        else -> content.addView(
                            buildRow(row).apply { tag = "pref:${row.key}" },
                            rowParams(),
                        )
                    }
                }
            }

            return ScrollView(activity).apply {
                tag = GbpSettingsHost.TAG_OVERLAY
                isClickable = true
                setBackgroundColor(palette.background)
                addView(
                    content,
                    ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    ),
                )
            }
        }

        private fun buildRow(row: SettingsRow): View = when (row.control) {
            SettingsControl.SWITCH -> buildSwitchRow(row)
            SettingsControl.STEPPER -> buildStepperRow(row)
            SettingsControl.TEXT -> buildFieldRow(row, numeric = false)
            SettingsControl.NUMBER_FIELD -> buildFieldRow(row, numeric = true)
            SettingsControl.CHOICE -> buildChoiceRow(row)
        }

        private fun buildSwitchRow(row: SettingsRow): LinearLayout {
            val container = cardContainer()
            addIcon(container, row.key)
            container.addView(labelColumn(row), weightedLabelParams())
            container.addView(materialSwitch(row))
            return container
        }

        /**
         * A decimal stepper stored as a String pref. The integer index is recomputed from [row.min]
         * on every click, so repeated taps cannot drift. The stored value keeps the module's
         * shortest form ("1.0", "0.25", "0.05"); the on-screen value is shown with the spec's fixed
         * decimals ("1.00×", target-like).
         */
        private fun buildStepperRow(row: SettingsRow): LinearLayout {
            val min = row.min ?: 0.0
            val max = row.max ?: 0.0
            val step = row.step ?: 1.0
            val lastIndex = ((max - min) / step).roundToInt().coerceAtLeast(0)

            val container = cardContainer()
            addIcon(container, row.key)

            val valueView = textView("", 13f, Typeface.NORMAL, palette.secondary).apply {
                tag = "value:${row.key}"
            }
            val label = labelColumn(row).apply { addView(valueView) }
            container.addView(label, weightedLabelParams())

            fun currentIndex(): Int {
                val stored = GbpPrefs.string(activity, row.key).toDoubleOrNull()
                    ?: (row.default as? String)?.toDoubleOrNull()
                    ?: min
                return ((stored.coerceIn(min, max) - min) / step).roundToInt().coerceIn(0, lastIndex)
            }

            fun render(index: Int): String =
                displayStepper(min + index * step, row.decimals) + row.suffix

            fun write(index: Int) {
                val clamped = index.coerceIn(0, lastIndex)
                GbpPrefs.setString(
                    activity,
                    row.key,
                    formatStepper(min + clamped * step, row.decimals),
                )
                valueView.text = render(clamped)
            }

            val minus = outlinePill("-").apply {
                tag = "minus:${row.key}"
                setOnClickListener { write(currentIndex() - 1) }
            }
            val plus = outlinePill("+").apply {
                tag = "plus:${row.key}"
                setOnClickListener { write(currentIndex() + 1) }
            }

            container.addView(
                minus,
                LinearLayout.LayoutParams(space(56), space(40)),
            )
            container.addView(
                plus,
                LinearLayout.LayoutParams(space(56), space(40)).apply { marginStart = space(8) },
            )
            valueView.text = render(currentIndex())
            return container
        }

        /**
         * A single-line text pref (or a digits-only number pref) in an outlined box with a floating
         * label. The **outer row owns the label**: the label sits at the outer top (y=0) and the box
         * starts [space] 8dp lower, so the label's bottom half crosses the box's top border while
         * the whole label stays inside the row's bounds. No negative margin and no clipping.
         *
         * [surface] is the color behind the field: the page background for standalone fields, the
         * card tone for fields nested in the Text shortcut card. The label paints the same color so
         * it masks the border. Commits on focus loss and on the IME Done action; never logs.
         */
        private fun buildFieldRow(
            row: SettingsRow,
            numeric: Boolean,
            surface: Int = palette.background,
        ): FrameLayout {
            val outer = FrameLayout(activity).apply {
                background = transparentBackground()
                clipChildren = false
                clipToPadding = false
            }
            val box = FrameLayout(activity).apply {
                background = outlinedBox(surface)
                minimumHeight = space(64)
                clipChildren = false
                clipToPadding = false
            }

            val edit = EditText(activity).apply {
                tag = "control:${row.key}"
                setSingleLine(true)
                setText(GbpPrefs.string(activity, row.key))
                textSize = 16f
                setTextColor(palette.title)
                background = null
                setPaddingRelative(0, 0, 0, 0)
                if (numeric) {
                    inputType = InputType.TYPE_CLASS_NUMBER
                    filters = arrayOf(InputFilter { source, start, end, _, _, _ ->
                        val digits = source.subSequence(start, end).filter { it.isDigit() }
                        if (digits.length == end - start) null else digits
                    })
                } else {
                    inputType = InputType.TYPE_CLASS_TEXT
                }
                imeOptions = EditorInfo.IME_ACTION_DONE
            }

            fun commit() {
                GbpPrefs.setString(activity, row.key, edit.text?.toString() ?: "")
            }

            edit.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) commit() }
            edit.setOnEditorActionListener { _, actionId, event ->
                val enter = event != null && event.keyCode == KeyEvent.KEYCODE_ENTER
                if (actionId == EditorInfo.IME_ACTION_DONE || enter) {
                    commit()
                    true
                } else {
                    false
                }
            }

            box.addView(
                edit,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply {
                    marginStart = space(12)
                    marginEnd = space(12)
                    topMargin = space(20)
                    bottomMargin = space(12)
                },
            )

            // The box starts 8dp down; the 8dp above it is the room the label straddles.
            outer.addView(
                box,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply {
                    gravity = Gravity.TOP
                    topMargin = space(8)
                },
            )

            val label = TextView(activity).apply {
                text = row.title
                textSize = 12f
                setTextColor(palette.secondary)
                tag = "title:${row.key}"
                setPaddingRelative(space(4), 0, space(4), 0)
                background = GradientDrawable().apply { setColor(surface) }
            }
            outer.addView(
                label,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    marginStart = space(12)
                    // At the outer top: the label's lower half crosses the border at y=8dp.
                    topMargin = 0
                },
            )
            return outer
        }

        /** One outlined pill per allowed option; the selected pill is accent-filled with white text. */
        private fun buildChoiceRow(row: SettingsRow): LinearLayout {
            val options = row.options ?: emptyList()
            val container = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                background = cardBackground()
                setPaddingRelative(space(12), space(10), space(12), space(10))
            }

            val header = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            addIcon(header, row.key)
            header.addView(
                textView(row.title, 16f, Typeface.NORMAL, palette.title).apply {
                    tag = "title:${row.key}"
                },
                weightedLabelParams(),
            )
            container.addView(
                header,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )

            val buttons = ArrayList<Button>(options.size)
            fun applySelection(selected: String) {
                for (button in buttons) {
                    val isSelected = button.text.toString() == selected
                    button.isSelected = isSelected
                    button.background = pillBackground(isSelected)
                    button.setTextColor(if (isSelected) Color.WHITE else palette.title)
                }
            }

            val optionRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPaddingRelative(0, space(8), 0, 0)
            }
            val selected = GbpPrefs.string(activity, row.key)
            for (option in options) {
                val button = outlinePill(option).apply {
                    tag = "choice:${row.key}:$option"
                    minWidth = space(56)
                    minimumWidth = space(56)
                    minHeight = space(40)
                    minimumHeight = space(40)
                    setPaddingRelative(space(16), 0, space(16), 0)
                    setOnClickListener {
                        GbpPrefs.setString(activity, row.key, option)
                        applySelection(option)
                    }
                }
                buttons.add(button)
                optionRow.addView(
                    button,
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        space(40),
                    ).apply { marginEnd = space(8) },
                )
            }
            container.addView(optionRow)
            applySelection(selected)
            return container
        }

        /**
         * The one Text shortcut card: the header row plus both shortcut fields live inside this
         * single card. The header keeps the `pref:btn_shortcut_enabled` tag and its switch so the
         * toggle still owns the feature; the two fields keep their `pref:` tags but are descendants
         * of the card (not separate cards). The columns stay at the card's 12dp inset.
         */
        private fun buildShortcutCard(header: SettingsRow): LinearLayout {
            val card = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                tag = TAG_SHORTCUT_CARD
                background = cardBackground()
                setPaddingRelative(space(12), space(10), space(12), space(10))
            }

            val headerRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                tag = "pref:${header.key}"
                background = transparentBackground()
            }
            addIcon(headerRow, header.key)
            headerRow.addView(labelColumn(header), weightedLabelParams())
            headerRow.addView(materialSwitch(header))
            card.addView(
                headerRow,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )

            for (key in SHORTCUT_FIELD_KEYS) {
                val field = SettingsSpec.rows.first { it.key == key }
                val fieldRow = buildFieldRow(field, numeric = false, surface = palette.card).apply {
                    tag = "pref:${field.key}"
                }
                card.addView(
                    fieldRow,
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    ).apply { topMargin = space(8) },
                )
            }
            return card
        }

        private fun materialSwitch(row: SettingsRow): MaterialSwitch =
            MaterialSwitch(
                activity,
                palette.switchOnTrack,
                palette.switchOffTrack,
                palette.switchOnThumb,
                palette.switchOffThumb,
            ).apply {
                tag = "control:${row.key}"
                isChecked = GbpPrefs.bool(activity, row.key)
                setOnCheckedChangeListener { _, checked ->
                    GbpPrefs.setBool(activity, row.key, checked)
                }
            }

        // ── Cards, icons and shared controls ─────────────────────────────

        private fun cardContainer(): LinearLayout =
            LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = cardBackground()
                setPaddingRelative(space(12), space(10), space(12), space(10))
            }

        private fun cardBackground(): GradientDrawable =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = space(12).toFloat()
                setColor(palette.card)
            }

        private fun outlinedBox(fill: Int): GradientDrawable =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = space(10).toFloat()
                setColor(fill)
                setStroke(space(1), palette.outline)
            }

        /** A transparent drawable so the row still reports a GradientDrawable background. */
        private fun transparentBackground(): GradientDrawable =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.TRANSPARENT)
            }

        private fun pillBackground(selected: Boolean): GradientDrawable =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = space(20).toFloat()
                if (selected) {
                    setColor(palette.accent)
                    setStroke(0, Color.TRANSPARENT)
                } else {
                    setColor(palette.card)
                    setStroke(space(1), palette.outline)
                }
            }

        /** Adds the row's glyph as the first child, or nothing when the drawable does not resolve. */
        private fun addIcon(container: LinearLayout, key: String) {
            val name = SettingsIcons.nameFor(key) ?: return
            val drawable = GlyphResolver.resolve(activity, name, palette.icon) ?: return
            val icon = ImageView(activity).apply {
                tag = "icon:$key"
                setImageDrawable(drawable)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            container.addView(
                icon,
                LinearLayout.LayoutParams(space(24), space(24)).apply { marginEnd = space(12) },
            )
        }

        private fun labelColumn(row: SettingsRow): LinearLayout =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                addView(
                    textView(row.title, 16f, Typeface.NORMAL, palette.title).apply {
                        tag = "title:${row.key}"
                    },
                )
                row.description?.let { desc ->
                    addView(
                        textView(desc, 13f, Typeface.NORMAL, palette.secondary).apply {
                            tag = "summary:${row.key}"
                        },
                    )
                }
            }

        private fun outlinePill(label: String): Button =
            Button(activity).apply {
                text = label
                textSize = 18f
                isAllCaps = false
                minWidth = 0
                minimumWidth = 0
                minHeight = 0
                minimumHeight = 0
                setPadding(0, 0, 0, 0)
                setTextColor(palette.title)
                background = pillBackground(selected = false)
                backgroundTintList = null
                stateListAnimator = null
                elevation = 0f
            }

        private fun weightedLabelParams(): LinearLayout.LayoutParams =
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = space(12)
            }

        private fun fullWidth(): LinearLayout.LayoutParams =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )

        private fun rowParams(): LinearLayout.LayoutParams =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = space(8) }

        private fun textView(text: String, sizeSp: Float, style: Int, color: Int): TextView =
            TextView(activity).apply {
                this.text = text
                textSize = sizeSp
                setTypeface(typeface, style)
                setTextColor(color)
            }

        /** `1.0` stays `1.0`; `1.25` stays `1.25`; `0` stays `0`; trailing zeros are trimmed. */
        private fun formatStepper(value: Double, decimals: Int): String {
            val formatted = String.format(Locale.US, "%.${decimals}f", value)
            if (!formatted.contains('.')) return formatted
            val trimmed = formatted.trimEnd('0')
            return if (trimmed.endsWith('.')) trimmed + "0" else trimmed
        }

        /** The fixed-decimal form shown on screen, e.g. `1.00` for a 2-decimal ratio. */
        private fun displayStepper(value: Double, decimals: Int): String =
            String.format(Locale.US, "%.${decimals}f", value)

        private fun space(dp: Int): Int =
            (dp * activity.resources.displayMetrics.density).roundToInt()
    }

    /** Opaque, target-matched colors; selected from `uiMode`, never from host theme attributes. */
    private data class Palette(
        val background: Int,
        val card: Int,
        val title: Int,
        val secondary: Int,
        val icon: Int,
        val outline: Int,
        val switchOnTrack: Int,
        val switchOnThumb: Int,
        val switchOffTrack: Int,
        val switchOffThumb: Int,
        val accent: Int,
    )

    private fun paletteFor(activity: Activity): Palette {
        val dark = (activity.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        return if (dark) DARK else LIGHT
    }

    private val DARK = Palette(
        background = 0xFF171114.toInt(),
        card = 0xFF2A2225.toInt(),
        title = 0xFFEAE0E4.toInt(),
        secondary = 0xFFC8BFC3.toInt(),
        icon = 0xFFEADFE4.toInt(),
        outline = 0xFF6B5E64.toInt(),
        switchOnTrack = 0xFFF7A8C0.toInt(),
        switchOnThumb = 0xFF7A1239.toInt(),
        switchOffTrack = 0xFF4A3F44.toInt(),
        switchOffThumb = 0xFFB9AEB4.toInt(),
        accent = 0xFFF03971.toInt(),
    )

    private val LIGHT = Palette(
        background = 0xFFFDFBFF.toInt(),
        card = 0xFFF3EDF1.toInt(),
        title = 0xFF1C1B1F.toInt(),
        secondary = 0xFF5E5459.toInt(),
        icon = 0xFF3A3035.toInt(),
        outline = 0xFF8A7F85.toInt(),
        switchOnTrack = 0xFFF7A8C0.toInt(),
        switchOnThumb = 0xFF7A1239.toInt(),
        switchOffTrack = 0xFFCAC4D0.toInt(),
        switchOffThumb = 0xFFFFFFFF.toInt(),
        accent = 0xFFF03971.toInt(),
    )

    private const val TAG_TITLE = "gbp:title"
    private const val TAG_SUBTITLE = "gbp:subtitle"

    /** The one card that owns the Text shortcut header and both shortcut fields. */
    internal const val TAG_SHORTCUT_CARD = "gbp:shortcut_card"
    private const val SHORTCUT_HEADER_KEY = "btn_shortcut_enabled"
    private val SHORTCUT_FIELD_KEYS = listOf("shortcut_text_1", "shortcut_text_2")
}
