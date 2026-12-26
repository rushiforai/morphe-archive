package app.noam.patches.geocaching.photos

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.geocaching.misc.extension.extensionHookPatch
import app.noam.patches.geocaching.shared.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/** A Download button in the photo viewer (log and cache photos), saving to Pictures/Geocaching. */
internal val photoDownloadPatch = bytecodePatch(
    name = "Download photos",
    description = "Adds a Download button to the photo viewer that saves the photo to Pictures/Geocaching.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(extensionHookPatch)

    execute {
        // DrawImageViewer, the one composable behind every photo viewer. It reads the current page's photo
        // (Lwp5;) and shows its name when it has one; the photo's null check there is where the button hooks in.
        val viewer = mutableClassDefBy("Lcom/groundspeak/geocaching/intro/ui/componentlibrary/j;").methods.first {
            it.name == "b" && it.parameterTypes.firstOrNull()?.toString() == "Lno6;"
        }
        viewer.apply {
            val nameRead = instructions.withIndex().indexOfFirst { (i, it) ->
                it.opcode == Opcode.IGET_OBJECT && i > 0 && instructions.elementAt(i - 1).opcode == Opcode.IF_EQZ &&
                    (it as ReferenceInstruction).reference.toString() == "Lwp5;->b:Ljava/lang/String;"
            }
            require(nameRead > 0) { "Current photo not found in the photo viewer" }
            val photo = getInstruction<TwoRegisterInstruction>(nameRead).registerB
            val composer = instructions.drop(nameRead).first {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    (it as ReferenceInstruction).reference.toString() == "Lli4;->g0(I)V"
            }.let { (it as FiveRegisterInstruction).registerC }
            // Before the null check, so it runs on every draw; both registers are v0-v15 there.
            addInstructions(
                nameRead - 1,
                "invoke-static { v$composer, v$photo }, ${Constants.GC_IMAGE_SAVE}->viewerShows(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
    }
}
