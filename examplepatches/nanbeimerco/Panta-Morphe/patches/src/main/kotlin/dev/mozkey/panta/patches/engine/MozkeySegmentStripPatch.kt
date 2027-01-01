package dev.mozkey.panta.patches.engine

import com.akshaykadam.pixelboard.patches.gboard.shared.addHelperMethodIfMissing
import com.akshaykadam.pixelboard.patches.gboard.shared.instructionIndices
import com.akshaykadam.pixelboard.patches.gboard.shared.isMethodReference
import com.akshaykadam.pixelboard.patches.gboard.shared.mutableClass
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallId
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.addInstruction
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch
import com.akshaykadam.pixelboard.patches.shared.replaceInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import dev.mozkey.panta.patches.extension.pantaExtensionCarrierPatch

private const val IMS_TYPE = "Landroid/inputmethodservice/InputMethodService;"
private const val VIEW_TYPE = "Landroid/view/View;"
private const val INSETS_TYPE = "Landroid/inputmethodservice/InputMethodService\$Insets;"
private const val SEGMENT_STRIP_CLASS = "Ldev/mozkey/bridge/SegmentStrip;"
private const val WRAP_VIEW_REF = "$SEGMENT_STRIP_CLASS->wrap($IMS_TYPE$VIEW_TYPE)$VIEW_TYPE"
private const val FIX_INSETS_REF = "$SEGMENT_STRIP_CLASS->fixInsets($IMS_TYPE$INSETS_TYPE)V"

private val ADJUST_INSETS = RuntimeCallId.KEYBOARD_APPEARANCE_ADJUST_INSETS

internal val mozkeySegmentStripPatch = bytecodePatch(
    description = "Hook LatinIME setInputView and onComputeInsets for Mozkey segment strip.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(pantaExtensionCarrierPatch)

    execute {
        val latinIme = mutableClass(LATIN_IME_CLASS)
        val superClass = latinIme.superclass
            ?: error("$LATIN_IME_CLASS has no superclass")

        latinIme.addHelperMethodIfMissing(
            name = "setInputView",
            parameterTypes = listOf(VIEW_TYPE),
            returnType = "V",
            accessFlags = AccessFlags.PUBLIC.value,
            registerCount = 2,
            body = """
                invoke-static {p0, p1}, $WRAP_VIEW_REF
                move-result-object p1
                invoke-super {p0, p1}, $superClass->setInputView($VIEW_TYPE)V
                return-void
            """,
        )

        val onComputeInsets = findMethodInHierarchy(
            startClassType = LATIN_IME_CLASS,
            methodName = "onComputeInsets",
            parameterTypes = listOf(INSETS_TYPE),
            returnType = "V",
        )
        val instructions = onComputeInsets.implementation?.instructions
            ?: error("onComputeInsets has no implementation")
        if (instructions.any { it.isMethodReference(FIX_INSETS_REF) }) {
            return@execute
        }

        val returnIndices = onComputeInsets.instructionIndices("RETURN_VOID")
        check(returnIndices.isNotEmpty()) {
            "Expected at least one return-void in ${onComputeInsets.definingClass}->onComputeInsets"
        }
        // Replace each return-void in reverse order so branch labels pointing to a return-void
        // still execute SegmentStrip.fixInsets(this, insets) before returning. It goes before PixelBoard's
        // own adjustment for inverted corners, whichever patch comes first: the strip stands on the
        // keyboard's real edge.
        returnIndices.asReversed().forEach { returnIndex ->
            val adjusts = returnIndex > 0 &&
                onComputeInsets.implementation!!.instructions.elementAt(returnIndex - 1)
                    .isMethodReference(RuntimeAbiCatalog.abi(ADJUST_INSETS).reference)
            val at = if (adjusts) returnIndex - 1 else returnIndex
            onComputeInsets.replaceInstruction(at, "invoke-static/range {p0 .. p1}, $FIX_INSETS_REF")
            onComputeInsets.addInstruction(
                at + 1,
                if (adjusts) RuntimeCallEmitter.invoke(ADJUST_INSETS, "p0 .. p1") else "return-void",
            )
        }
    }
}
