package patches.universal.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

/** Early-returns a fingerprinted method with a type-appropriate constant. */
internal fun BytecodePatchContext.safeEarlyReturnFingerprint(fingerprint: Fingerprint): Boolean {
    val method = fingerprint.methodOrNull ?: return false
    val impl = method.implementation ?: return false
    if (impl.registerCount < 1) return false
    return try {
        when (val ret = method.returnType) {
            "V" -> method.addInstruction(0, "return-void")
            "Z", "I", "B", "S", "C" -> method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            "J" -> method.addInstructions(0, "const-wide v0, 0x0\nreturn-wide v0")
            "F" -> method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            "D" -> method.addInstructions(0, "const-wide v0, 0x0\nreturn-wide v0")
            else -> method.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }
        true
    } catch (_: Exception) {
        false
    }
}
