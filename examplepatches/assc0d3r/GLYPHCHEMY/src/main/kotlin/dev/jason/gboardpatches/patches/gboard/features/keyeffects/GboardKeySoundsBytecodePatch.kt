package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.indexOfFirstFieldAccess
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardKeySoundsBytecodePatch = bytecodePatch(
    description = "Mute stock key sound when Custom Key Sounds is enabled, by hooking afyq.g(View,int) before AudioManager.playSoundEffect.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val playSound = findMutableMethodOrThrow(GboardKeySoundsTargets.playSound)
        val instructions = playSound.implementation?.instructions
            ?: error("No instructions in ${GboardKeySoundsTargets.playSound.reference}")

        // Find the AudioManager field access: iget-object v0, p0, Lafyq;->i:Latta;
        val audioManagerIndex = playSound.indexOfFirstFieldAccess(
            definingClass = "Lafyq;",
            name = "i",
            type = "Latta;",
        )
        check(audioManagerIndex >= 0) {
            "Could not find Lafyq->i:Latta; field access in ${GboardKeySoundsTargets.playSound.reference}"
        }

        // Check if this hook is already installed
        val runtimeAbi = RuntimeAbiCatalog.abi(RuntimeCallId.KEY_SOUNDS_RUNTIME_IS_CUSTOM_SOUND_ENABLED)
        val alreadyHooked = instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.toString() == runtimeAbi.reference
        }
        check(!alreadyHooked) { "Custom Key Sounds bytecode hook already installed" }

        // Insert before the AudioManager lookup:
        //   invoke-virtual {p1}, View->getContext()Landroid/content/Context;
        //   move-result-object v0
        //   invoke-static {v0}, GboardKeyEffectsSettings->isCustomSoundEnabled(Context)Z
        //   move-result v0
        //   if-eqz v0, :gboard_ks_keep_sound
        //   const/4 p2, 0x0
        // :gboard_ks_keep_sound
        // (v0 is about to be overwritten by the original iget-object, so it's safe to reuse)
        val hookSmali = """
            invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

            move-result-object v0

            invoke-static {v0}, ${runtimeAbi.reference}

            move-result v0

            if-eqz v0, :gboard_ks_keep_sound

            const/4 p2, 0x0

            :gboard_ks_keep_sound
        """.trimIndent()

        playSound.addInstructions(audioManagerIndex, hookSmali)
    }
}
