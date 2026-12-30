package app.template.patches.ekstrabladet.misc.textsize

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.ekstrabladet.misc.WebViewSetupFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_EKSTRABLADET
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Follow system text size"
private const val GET_SETTINGS = "Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;"

@Suppress("unused")
val followSystemTextSizePatch = bytecodePatch(
    name = PATCH,
    description = "Shows articles in the text size set on your phone.",
) {
    compatibleWith(COMPATIBILITY_EKSTRABLADET)

    execute {
        WebViewSetupFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            fun call(index: Int) = (code.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
            // webView.getSettings().setTextZoom(100)
            val at = code.indices.single { call(it)?.name == "setTextZoom" }
            val settings = (code[at] as FiveRegisterInstruction).registerC
            val zoom = (code[at] as FiveRegisterInstruction).registerD
            val hundred = code[at - 1]
            if ((hundred as? NarrowLiteralInstruction)?.narrowLiteral != 100 || (hundred as OneRegisterInstruction).registerA != zoom ||
                (code[at - 2] as? OneRegisterInstruction)?.registerA != settings || call(at - 3)?.toString() != GET_SETTINGS
            ) {
                throw PatchException("$PATCH: the text zoom is no longer a fixed 100")
            }
            val webView = (code[at - 3] as FiveRegisterInstruction).registerC
            requireNoBranchTargetAt(at, PATCH)

            // zoom = Math.round(getResources().getConfiguration().fontScale * 100), what a WebView starts with by itself.
            // The settings register holds the 100 meanwhile, and gets the settings again after it.
            addInstructionsChecked(
                at,
                """
                    invoke-virtual { v$webView }, Landroid/view/View;->getContext()Landroid/content/Context;
                    move-result-object v$zoom
                    invoke-virtual { v$zoom }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
                    move-result-object v$zoom
                    invoke-virtual { v$zoom }, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
                    move-result-object v$zoom
                    iget v$zoom, v$zoom, Landroid/content/res/Configuration;->fontScale:F
                    const/high16 v$settings, 0x42c80000
                    mul-float/2addr v$zoom, v$settings
                    invoke-static { v$zoom }, Ljava/lang/Math;->round(F)I
                    move-result v$zoom
                    invoke-virtual { v$webView }, $GET_SETTINGS
                    move-result-object v$settings
                """,
            )
        }
    }
}
