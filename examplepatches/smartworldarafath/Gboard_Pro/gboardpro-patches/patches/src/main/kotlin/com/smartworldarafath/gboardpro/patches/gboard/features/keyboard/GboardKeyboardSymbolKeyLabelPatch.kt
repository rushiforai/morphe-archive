package com.smartworldarafath.gboardpro.patches.gboard.features.keyboard

import com.smartworldarafath.gboardpro.patches.gboard.shared.GboardMethodTarget
import com.smartworldarafath.gboardpro.patches.gboard.shared.findMutableMethodOrNull
import com.smartworldarafath.gboardpro.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import com.smartworldarafath.gboardpro.patches.gboard.shared.isMethodReference
import com.smartworldarafath.gboardpro.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import com.smartworldarafath.gboardpro.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import com.smartworldarafath.gboardpro.patches.gboard.shared.runtimeabi.RuntimeCallId
import com.smartworldarafath.gboardpro.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.smartworldarafath.gboardpro.patches.shared.MutableMethod
import com.smartworldarafath.gboardpro.patches.shared.addInstructions
import com.smartworldarafath.gboardpro.patches.shared.bytecodePatch

private val autoCenterScaleTextViewSetTextTarget = GboardMethodTarget(
    classType = "Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;",
    name = "setText",
    parameterTypes = listOf("Ljava/lang/CharSequence;", "Landroid/widget/TextView\$BufferType;"),
    returnType = "V",
)

internal val gboardKeyboardSymbolKeyLabelPatch = bytecodePatch(
    description = "Sanitize symbol key and other softkey labels to remove literal escaping artifacts at runtime.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val methodsToHook = mutableSetOf<MutableMethod>()

        // Hook on-screen key label rendering in AutoCenterScaleTextView
        findMutableMethodOrNull(autoCenterScaleTextViewSetTextTarget)?.let { methodsToHook.add(it) }

        val call = RuntimeCallId.KEYBOARD_RUNTIME_SANITIZE_KEY_LABEL
        for (method in methodsToHook) {
            val implementation = method.implementation ?: continue
            val instructions = implementation.instructions
            if (instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) {
                continue
            }

            // In AutoCenterScaleTextView.setText(CharSequence, BufferType), p1 is CharSequence.
            method.addInstructions(
                0,
                """
                    ${RuntimeCallEmitter.invoke(call, "p1")}
                    move-result-object p1
                """.trimIndent()
            )
        }
    }
}
