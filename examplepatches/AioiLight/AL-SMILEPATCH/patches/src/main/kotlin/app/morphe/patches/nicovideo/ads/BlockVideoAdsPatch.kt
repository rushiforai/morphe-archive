package app.morphe.patches.nicovideo.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val blockVideoAdsPatch = patch(
    name = "Block video ads",
    description = "Blocks video ads in video player.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        val method = RequestAdsFingerprint.method
        val instructions = method.implementation!!.instructions
        val index = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.name == "setAdTagUrl"
        }
        if (index < 0) throw PatchException("setAdTagUrl call not found in the requestAds method")
        val urlRegister = (instructions[index] as FiveRegisterInstruction).registerD
        method.addInstructions(index, "const-string v$urlRegister, \"https://127.0.0.1:9/\"")
    }
}
