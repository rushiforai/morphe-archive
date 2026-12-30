package app.template.patches.berlingske.misc.textsize

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.template.patches.shared.Constants.COMPATIBILITY_BERLINGSKE
import app.template.patches.shared.Constants.COMPATIBILITY_BT
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The one screen, whose WebView shows the whole paper. It fixes the text zoom at 100 %.
internal object WrapperOnCreateFingerprint : Fingerprint(
    definingClass = "Ldk/berlingske/webwrapper/ui/wrapper/WrapperActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(methodCall(definingClass = "Landroid/webkit/WebSettings;", name = "setTextZoom")),
)

@Suppress("unused")
val followSystemTextSizePatch = bytecodePatch(
    name = "Follow system text size",
    description = "Shows articles in the text size set on your phone.",
) {
    compatibleWith(COMPATIBILITY_BERLINGSKE, COMPATIBILITY_BT)

    execute {
        WrapperOnCreateFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val at = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setTextZoom" }
            val call = code[at] as FiveRegisterInstruction
            val zoom = call.registerD
            val stock = code[at - 1]
            if ((stock as? NarrowLiteralInstruction)?.narrowLiteral != 100 || (stock as OneRegisterInstruction).registerA != zoom) {
                throw PatchException("Follow system text size: the text zoom is no longer a fixed 100")
            }
            requireNoBranchTargetAt(at, "Follow system text size")

            // zoom = Math.round(getResources().getConfiguration().fontScale * 100), what a WebView starts with by itself.
            val hundred = findFreeRegister(at, call.registerC, zoom)
            addInstructionsChecked(
                at,
                """
                    invoke-virtual/range { p0 .. p0 }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
                    move-result-object v$zoom
                    invoke-virtual { v$zoom }, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
                    move-result-object v$zoom
                    iget v$zoom, v$zoom, Landroid/content/res/Configuration;->fontScale:F
                    const/high16 v$hundred, 0x42c80000
                    mul-float/2addr v$zoom, v$hundred
                    invoke-static { v$zoom }, Ljava/lang/Math;->round(F)I
                    move-result v$zoom
                """,
            )
        }
    }
}
