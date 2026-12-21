package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import cv.nguoiquanli.nqlpatches.patches.shared.uniqueMatch

private const val ROOT = "Lcom/soundcloud/android/"

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

context(context: BytecodePatchContext)
private fun target(owner: String, name: String, result: String, vararg parameters: String) =
    Fingerprint(
        definingClass = "$ROOT$owner;",
        name = name,
        returnType = result,
        parameters = parameters.toList(),
    ).uniqueMatch().method

internal val profileMessage = bytecodePatch {
    dependsOn(soundCloudExtension)

    execute {
        // Hide the Message icon button on User / Artist Profile headers (both standard & revamped Compose profiles).
        target("profile/data/ApiCanSendMessageResponse", "<init>", "V", "Z", "Ljava/lang/String;")
            .addInstructions(0, "const/4 p1, 0x0")

        target("profile/data/ApiCanSendMessageResponse", "isSendAllowed", "Z")
            .addInstructions(
                0,
                """
                    const/4 p0, 0x0
                    return p0
                """.trimIndent(),
            )

    }
}
