package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/simpletimetracker/CustomIcons;"
private const val ICON_IMAGE_REPO = "Lcom/example/util/simpletimetracker/core/repo/IconImageRepo;"
private const val ICON_VIEW = "Lcom/example/util/simpletimetracker/feature_views/IconView;"
private const val ICON_VIEW_BINDING =
    "Lcom/example/util/simpletimetracker/feature_views/databinding/IconViewLayoutBinding;"
private const val ICON_SELECTION_VIEW_DATA =
    "Lcom/example/util/simpletimetracker/feature_icon_selection/api/viewData/IconSelectionViewData;"
private const val RECORD_TYPE_ICON_TEXT =
    "Lcom/example/util/simpletimetracker/feature_views/viewData/RecordTypeIcon\$Text;"

@Suppress("unused")
val customIconsPatch = bytecodePatch(
    name = "Custom icons",
    description = "Adds custom vector (.xml, .svg) and full-color image (.png, .webp) icons from " +
        "Android/data/com.razeeman.util.simpletimetracker/files/custom_icons to the icon picker " +
        "with filename search.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Append custom files to the last icon group (R.array.icon_toggle) so built-in hint indices stay aligned.
        GetImagesFingerprint.method.apply {
            val returnIndex = implementation!!.instructions
                .indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) throw PatchException("IconImageRepo.getImages has no return.")

            addInstructions(
                returnIndex,
                """
                    iget-object v1, p0, $ICON_IMAGE_REPO->context:Landroid/content/Context;
                    sget v2, Lcom/example/util/simpletimetracker/resources/R${'$'}drawable;->app_unknown:I
                    invoke-static {v1, v0, v2}, $EXTENSION_CLASS->endImages(Landroid/content/Context;Ljava/util/Map;I)V
                """
            )
            addInstructions(
                0,
                """
                    sget v0, Lcom/example/util/simpletimetracker/core/R${'$'}array;->icon_toggle:I
                    invoke-static {p1, v0}, $EXTENSION_CLASS->beginImages(II)V
                """
            )
        }

        // 2. Clear recycled untinted bitmaps when a built-in drawable binds ivIconViewImage background.
        SetImageIconFingerprint.method.apply {
            val setBgIndex = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "setBackgroundResource"
            }
            if (setBgIndex < 0) throw PatchException("IconView.setImageIcon has no setBackgroundResource call.")
            addInstruction(
                setBgIndex,
                "invoke-static {v1}, $EXTENSION_CLASS->clearImage(Landroid/widget/ImageView;)V"
            )
        }

        // 3. Render xml:/svg:/img: names in IconView before text/emoji fallback.
        SetTextIconFingerprint.method.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $ICON_VIEW->binding:$ICON_VIEW_BINDING
                iget-object v1, v0, $ICON_VIEW_BINDING->ivIconViewImage:Landroidx/appcompat/widget/AppCompatImageView;
                iget-object v0, v0, $ICON_VIEW_BINDING->tvIconViewEmoji:Landroidx/appcompat/widget/AppCompatTextView;
                invoke-static {v1, v0, p1}, $EXTENSION_CLASS->showIconText(Landroid/widget/ImageView;Landroid/widget/TextView;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                return-void
            """,
            ExternalLabel("original", SetTextIconFingerprint.method.getInstruction(0))
        )

        // 4. Render custom icons in picker cells (also clears recycled src drawables).
        BindIconSelectionItemFingerprint.method.apply {
            val setTagIndex = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "setTag"
            }
            if (setTagIndex < 0) throw PatchException("Icon picker cell has no setTag call.")

            addInstructions(
                setTagIndex + 1,
                """
                    move-object v0, p2
                    check-cast v0, $ICON_SELECTION_VIEW_DATA
                    invoke-virtual {v0}, $ICON_SELECTION_VIEW_DATA->getIconName()Ljava/lang/String;
                    move-result-object v0
                    invoke-static {v1, v0}, $EXTENSION_CLASS->showPickerIcon(Landroid/widget/ImageView;Ljava/lang/String;)V
                """
            )
        }

        // 5. Prevent double-dimming on filtered xml:/svg: icons (they already use colorIconFiltered tint).
        // toIconAlpha has 0 locals (p0=v0, p1=v1, p2=v2) and never reads p0, so p0 is free scratch.
        ToIconAlphaFingerprint.method.addInstructionsWithLabels(
            0,
            """
                if-eqz p2, :default_alpha
                instance-of p0, p1, $RECORD_TYPE_ICON_TEXT
                if-eqz p0, :default_alpha
                move-object p0, p1
                check-cast p0, $RECORD_TYPE_ICON_TEXT
                invoke-virtual {p0}, $RECORD_TYPE_ICON_TEXT->getText()Ljava/lang/String;
                move-result-object p0
                invoke-static {p0}, $EXTENSION_CLASS->isTintedCustomIcon(Ljava/lang/String;)Z
                move-result p0
                if-eqz p0, :default_alpha
                const/high16 p0, 0x3f800000
                return p0
            """,
            ExternalLabel("default_alpha", ToIconAlphaFingerprint.method.getInstruction(0))
        )

        // 6. Populate search keywords from filename stem when custom icons have no built-in hint entry.
        IconImageInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p3}, $EXTENSION_CLASS->searchHint(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p3
            """
        )
    }
}
