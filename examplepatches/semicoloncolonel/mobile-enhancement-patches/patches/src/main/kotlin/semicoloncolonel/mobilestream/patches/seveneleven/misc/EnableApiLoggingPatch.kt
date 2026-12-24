package semicoloncolonel.mobilestream.patches.seveneleven.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import semicoloncolonel.mobilestream.patches.seveneleven.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Enable API debug logging (OPT-IN, default OFF).
//
// FOR INSPECTION/DEBUGGING. This writes full HTTP request and response bodies
// to logcat, including auth tokens and personal data. Do not leave it on for
// everyday use.
//
// The OkHttp builder in BaseOkhttpProvider adds an HttpLoggingInterceptor at
// Level.BODY, but only behind a release flag (CoreConfig.s(), hardcoded false):
//
//     invoke-interface {v1}, ...->s()Z
//     move-result v1
//     if-eqz v1, :skip            # skips the interceptor when the flag is off
//     new-instance ... HttpLoggingInterceptor ...
//
// The flag's move-result is replaced with a constant 1, so the interceptor is
// always added and every REST call (api.7-eleven.com) is logged. The gate is
// found by its shape, not by the obfuscated flag name: the if-eqz that guards
// the HttpLoggingInterceptor construction.
// ─────────────────────────────────────────────────────────────────────────────

private const val LOGGING_INTERCEPTOR = "Lokhttp3/logging/HttpLoggingInterceptor;"

internal object OkhttpLoggingGateFingerprint : Fingerprint(
    definingClass = "Lcom/sei/android/core/provider/BaseOkhttpProvider;",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE &&
                (it as? ReferenceInstruction)?.reference?.let { ref ->
                    (ref as? TypeReference)?.type == LOGGING_INTERCEPTOR
                } == true
        } == true
    },
)

@Suppress("unused")
val enableApiLoggingPatch = bytecodePatch(
    name = "Enable API debug logging (experimental)",
    description = "Experimental. FOR DEBUGGING: writes full HTTP request and response bodies, including tokens " +
        "and personal data, to logcat. Leave off for normal use.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = OkhttpLoggingGateFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // The new-instance of the logging interceptor; its guard is the nearest
        // if-eqz above it.
        val newInstanceIndex = instructions.indexOfFirst {
            it.opcode == Opcode.NEW_INSTANCE &&
                ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == LOGGING_INTERCEPTOR
        }
        if (newInstanceIndex < 0) throw PatchException("The logging interceptor was not found.")

        val gateIndex = (newInstanceIndex - 1 downTo 0).firstOrNull {
            instructions[it].opcode == Opcode.IF_EQZ
        } ?: throw PatchException("The logging gate was not found.")

        // The instruction before the if-eqz is the move-result of the flag.
        val moveResultIndex = gateIndex - 1
        val moveResult = instructions[moveResultIndex]
        if (moveResult.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("The logging gate did not have the expected shape.")
        }
        val register = (moveResult as OneRegisterInstruction).registerA
        method.replaceInstruction(moveResultIndex, "const/4 v$register, 0x1")
    }
}
