package app.yair.patches.mysudo.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val disableCallStatisticsPatch = patch(
    name = "Disable call statistics",
    description = "Twilio, the company that carries MySudo's calls, no longer gets quality and usage statistics about " +
        "them from your phone. Twilio still handles the calls themselves.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    execute {
        EnableVoiceInsightsFingerprint.method.addInstructions(0, "const/4 p0, 0x0")
        PublishVoiceEventFingerprint.method.addInstructions(0, "return-void")

        CreateVideoOptionsFingerprint.method.apply {
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.IGET_BOOLEAN && it.getReference<FieldReference>()?.name == "enableInsights"
            }
            if (index < 0) throw PatchException("The video call statistics setting was not found")
            val register = (instructions.elementAt(index) as TwoRegisterInstruction).registerA
            addInstructions(index + 1, "const/4 v$register, 0x0")
        }
    }
}
