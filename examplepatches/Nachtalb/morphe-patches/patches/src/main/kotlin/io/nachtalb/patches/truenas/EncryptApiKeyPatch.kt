package io.nachtalb.patches.truenas

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lio/nachtalb/extension/truenas/EncryptedPrefs;"
private const val PREFERENCES = "Landroid/content/SharedPreferences;"

/** Every place the app opens the preferences file that holds the server address and API key. */
private object OpenSettingsFingerprint : Fingerprint(
    filters = listOf(
        string("settings"),
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "getSharedPreferences",
            location = MatchAfterWithin(5),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val encryptApiKeyPatch = patch(
    name = "Encrypt API key",
    description = "Stores the TrueNAS API key encrypted with an Android Keystore key instead of as plain text. " +
        "A key that is already saved is encrypted on the next start.",
) {
    compatibleWith(COMPATIBILITY_TRUENAS_COMPANION)

    extendWith("extensions/truenas.mpe")

    execute {
        OpenSettingsFingerprint.matchAll().forEach { match ->
            val method = match.method

            // An unwrapped second call in the same method would write the key back as plain text.
            val opens = method.instructions.count {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getSharedPreferences"
            }
            if (opens != 1) {
                throw PatchException("$method opens preferences $opens times, expected 1")
            }

            val moveResult = match.instructionMatches.last()
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

            method.addInstructions(
                moveResult.index + 1,
                """
                    invoke-static { v$register }, $EXTENSION_CLASS->wrap($PREFERENCES)$PREFERENCES
                    move-result-object v$register
                """,
            )
        }
    }
}
