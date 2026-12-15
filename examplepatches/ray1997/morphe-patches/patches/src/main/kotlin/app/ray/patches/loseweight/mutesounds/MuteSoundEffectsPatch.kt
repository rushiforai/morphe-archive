package app.ray.patches.loseweight.mutesounds

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.ray.patches.shared.Constants.COMPATIBILITY_LOSEWEIGHT

@Suppress("unused")
val muteSoundEffectsPatch = bytecodePatch(
    name = "Remove sound effects",
    description = "Mutes the workout cheer and countdown cues. Music, video and voice guidance " +
        "are unchanged.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOSEWEIGHT)

    execute {
        val method = SoundPoolPlayFingerprint.method
        if (method.returnType != "V" || method.parameterTypes.map(CharSequence::toString) != listOf("I")) {
            throw PatchException(
                "Unexpected sound method ${method.name}${method.returnType}${method.parameterTypes}",
            )
        }
        val count = method.implementation?.instructions?.toList()?.size
            ?: throw PatchException("The sound method has no body")
        method.removeInstructions(0, count)
        method.addInstructions(0, "return-void")
    }
}
