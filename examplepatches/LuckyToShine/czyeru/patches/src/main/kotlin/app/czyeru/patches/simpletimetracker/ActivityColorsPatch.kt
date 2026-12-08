package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/simpletimetracker/ContrastText;"
private const val FEATURE_VIEWS = "Lcom/example/util/simpletimetracker/feature_views/"
private const val COLOR_STYLE = "${FEATURE_VIEWS}viewData/ColorStyle;"

@Suppress("unused")
val trueActivityColorsPatch = bytecodePatch(
    name = "True activity colors",
    description = "Shows activity colors exactly as picked in dark mode instead of dimming them to 80% brightness.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    execute {
        // ColorUtils.darkenColorByFactor is the only dark-mode dimming step for activity, record and picker colors.
        DarkenColorByFactorFingerprint.method.addInstruction(0, "return p1")
    }
}

private fun MutableMethod.returnVoidIndices() =
    implementation!!.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .ifEmpty { throw PatchException("$definingClass->$name has no return-void.") }
        .reversed()

@Suppress("unused")
val contrastTextPatch = bytecodePatch(
    name = "Readable text on bright colors",
    description = "Turns activity card text black when the card color is too bright for white text.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Cards whose text colors come from layout XML: recolor every TextView inside.
        // These methods have no locals (p0 = v0, p1 = v1), so the call only uses the parameters.
        listOf("RecordView", "RunningRecordView", "StatisticsView").forEach { view ->
            SetCardColorFingerprint(view).method.addInstruction(
                0,
                "invoke-static {p0, p1}, $EXTENSION_CLASS->tintTexts(Landroid/view/View;I)V"
            )
        }

        // 2. Cards whose name text follows setItemIconColor: remember the card brightness, then reapply the
        // icon color so the swap also happens when setItemColor runs after setItemIconColor.
        // The color parameter p1 is dead at return-void, so it is reused as scratch.
        fun reapplyIconColor(method: MutableMethod, view: String) = method.returnVoidIndices().forEach { index ->
            method.addInstructions(
                index,
                """
                    iget p1, p0, $FEATURE_VIEWS$view;->itemIconColor:I
                    invoke-static {p0, p1}, $EXTENSION_CLASS->originalIconColor(Landroid/view/View;I)I
                    move-result p1
                    invoke-virtual {p0, p1}, $FEATURE_VIEWS$view;->setItemIconColor(I)V
                """
            )
        }

        SetCardColorFingerprint("CategoryView").method.let { method ->
            reapplyIconColor(method, "CategoryView")
            method.addInstruction(0, "invoke-static {p0, p1}, $EXTENSION_CLASS->setCardColor(Landroid/view/View;I)V")
        }

        // RecordTypeView.setItemColor has 2 locals; v0 is written before the original code reads it.
        RecordTypeSetItemColorFingerprint.method.let { method ->
            reapplyIconColor(method, "RecordTypeView")
            method.addInstructions(
                0,
                """
                    invoke-virtual {p1}, $COLOR_STYLE->getPrimaryColor()I
                    move-result v0
                    invoke-static {p0, v0}, $EXTENSION_CLASS->setCardColor(Landroid/view/View;I)V
                """
            )
        }

        // setItemIconColor has 1 local; replace the requested color before the original code uses it.
        listOf("RecordTypeView", "CategoryView").forEach { view ->
            SetItemIconColorFingerprint(view).method.addInstructions(
                0,
                """
                    invoke-static {p0, p1}, $EXTENSION_CLASS->iconColor(Landroid/view/View;I)I
                    move-result p1
                """
            )
        }
    }
}
