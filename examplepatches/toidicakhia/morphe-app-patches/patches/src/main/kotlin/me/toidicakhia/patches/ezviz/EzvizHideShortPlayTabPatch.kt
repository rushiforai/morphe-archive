package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizHideShortPlayTabPatch = patch(
    name = "Hide ShortPlay tab",
    description = "Hides the ShortPlay tab from the bottom navigation bar.",
    default = true,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)

    execute {
        val method = EzvizMainTabOnFinishInflateFingerprint.match().method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("MainTab.onFinishInflate has no implementation")

        val markerIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Lcom/ezviz/videogosdk/cache/VideoGoSDKCacheData\$Companion;" &&
                        reference.name == "getAPP_SHORT_PLAY_GRAY"
                } == true
        }
        if (markerIndex == -1) {
            throw PatchException("Could not find the ShortPlay tab visibility check")
        }

        val setVisibilityIndex = (markerIndex + 1 until instructions.size).firstOrNull { index ->
            val instruction = instructions[index]
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Landroid/view/View;" && reference.name == "setVisibility"
                } == true
        } ?: throw PatchException("Could not find the ShortPlay tab setVisibility call")

        val (objectRegister, visibilityRegister) = when (val instruction = instructions[setVisibilityIndex]) {
            is FiveRegisterInstruction -> instruction.registerC to instruction.registerD
            is ThreeRegisterInstruction -> instruction.registerC to (instruction.registerC + 1)
            else -> throw PatchException("Unsupported ShortPlay setVisibility call format")
        }

        // Replace the call with the hidden visibility constant so the existing branch
        // target lands on it, then re-emit the original call right after it.
        method.replaceInstruction(setVisibilityIndex, "const/16 v$visibilityRegister, 0x8")
        method.addInstructions(
            setVisibilityIndex + 1,
            "invoke-virtual {v$objectRegister, v$visibilityRegister}, Landroid/view/View;->setVisibility(I)V",
        )
    }
}
