package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.settings.ThemeAttributes

/**
 * Photos' own Material 3 widgets, made from the classes Photos ships and styled by the attributes
 * its theme sets. R8 keeps these classes' names and constructors because Photos' layouts inflate
 * them, but not their own setters, so only framework methods are called on what is returned. Each
 * factory returns null when Photos' theme or classes lack the widget, and callers keep their own.
 */
internal object NativeWidgets {
    private const val MATERIAL = "com.google.android.material"

    /** Material 3's button emphasis levels, from strongest to weakest. */
    enum class ButtonStyle(val attr: String) {
        FILLED("materialButtonStyle"),
        TONAL("materialButtonTonalStyle"),
        OUTLINED("materialButtonOutlinedStyle"),
        TEXT("borderlessButtonStyle"),
    }

    /** Material 3's card styles. */
    enum class CardStyle(val attr: String) {
        FILLED("materialCardViewFilledStyle"),
        ELEVATED("materialCardViewElevatedStyle"),
        OUTLINED("materialCardViewOutlinedStyle"),
    }

    @JvmStatic
    fun button(context: Context, label: CharSequence, style: ButtonStyle): Button? =
        create<Button>(context, "$MATERIAL.button.MaterialButton", style.attr)?.apply {
            text = label
        }

    @JvmStatic
    fun card(context: Context, style: CardStyle): FrameLayout? =
        create(context, "$MATERIAL.card.MaterialCardView", style.attr)

    /**
     * An outlined text field and its input; the field's floating label comes from the input's hint.
     */
    @JvmStatic
    fun textField(context: Context, hint: CharSequence): Pair<LinearLayout, EditText>? {
        val field =
            create<LinearLayout>(
                context,
                "$MATERIAL.textfield.TextInputLayout",
                "textInputOutlinedStyle",
            )
        val input =
            field?.let {
                construct<EditText>(
                    it.context,
                    "$MATERIAL.textfield.TextInputEditText",
                    android.R.attr.editTextStyle,
                )
            } ?: return null
        input.hint = hint
        field.addView(
            input,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )
        return field to input
    }

    /** A removable chip, for a filter that is on. */
    @JvmStatic
    fun inputChip(context: Context, label: CharSequence): CompoundButton? =
        create<CompoundButton>(context, "$MATERIAL.chip.Chip", "chipStandaloneStyle")?.apply {
            text = label
        }

    /** A chip for a one-tap action, such as a preset. */
    @JvmStatic
    fun assistChip(context: Context, label: CharSequence): CompoundButton? =
        create<CompoundButton>(context, "$MATERIAL.chip.Chip", "chipStyle")?.apply { text = label }

    /** Buttons added to it join into one segmented control. */
    @JvmStatic
    fun segmentedGroup(context: Context): LinearLayout? =
        create(
            context,
            "$MATERIAL.button.MaterialButtonToggleGroup",
            "materialButtonToggleGroupStyle",
        )

    @JvmStatic
    fun switch(context: Context, label: CharSequence): CompoundButton? =
        create<CompoundButton>(
                context,
                "$MATERIAL.materialswitch.MaterialSwitch",
                "materialSwitchStyle",
            )
            ?.apply {
                text = label
            }

    @JvmStatic
    fun linearProgress(context: Context): ProgressBar? =
        create(
            context,
            "$MATERIAL.progressindicator.LinearProgressIndicator",
            "linearProgressIndicatorStyle",
        )

    @JvmStatic
    fun divider(context: Context): View? =
        create(context, "$MATERIAL.divider.MaterialDivider", "materialDividerStyle")

    private inline fun <reified T : View> create(
        context: Context,
        className: String,
        styleAttr: String,
    ): T? {
        // A theme that does not set the style attribute would give an unstyled widget; keep ours
        // instead.
        val attrId = ThemeAttributes.attrId(context, styleAttr)
        if (attrId == 0 || ThemeAttributes.resource(context, styleAttr) == 0) {
            return null
        }
        return construct(context, className, attrId)
    }

    private inline fun <reified T : View> construct(
        context: Context,
        className: String,
        attrId: Int,
    ): T? =
        runCatching {
                Class.forName(className)
                    .getConstructor(
                        Context::class.java,
                        AttributeSet::class.java,
                        Int::class.javaPrimitiveType,
                    )
                    .newInstance(context, null, attrId) as T
            }
            .onFailure { Logger.printException({ "Could not create $className" }, it) }
            .getOrNull()
}
