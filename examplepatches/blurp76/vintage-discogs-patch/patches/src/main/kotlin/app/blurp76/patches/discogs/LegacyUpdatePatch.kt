package app.blurp76.patches.discogs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.writeRegister
import com.android.tools.smali.dexlib2.Opcode

private object LegacyUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/discogs/app/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("android_deprecated"),
        methodCall(smali = "Lcom/discogs/app/MainActivity;->tokenGetVersionCode()I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_LE, MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val legacyUpdatePatch = patch(
    name = "Skip legacy update screen",
    description = "Skip the in-app update-required screen on Discogs 2.39.8.",
    default = true,
) {
    compatibleWith(discogsCompatibility)

    execute {
        val result = LegacyUpdateFingerprint.instructionMatchesOrNull?.getOrNull(2)
            ?: throw PatchException("Could not find the legacy update version check")
        LegacyUpdateFingerprint.method.addInstruction(
            result.index + 1,
            "const v${result.instruction.writeRegister}, 0x7fffffff",
        )
    }
}
