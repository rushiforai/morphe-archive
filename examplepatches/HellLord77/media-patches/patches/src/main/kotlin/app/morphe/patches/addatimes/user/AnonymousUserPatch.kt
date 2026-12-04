package app.morphe.patches.addatimes.user

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/addatimes/patches/AnonymousUserPatch;"

fun anonymousUserPatch(
    compatibility: Compatibility,
    sharedExtensionPatch: Patch,
    onCreateFingerprint: Fingerprint,
) = patch(
    name = "Anonymous user",
    description = "Log in as anonymous user.",
    default = true,
) {
    compatibleWith(compatibility)

    dependsOn(sharedExtensionPatch)

    execute {
        onCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(EXTENSION_CLASS, name, parameters, returnType),
                ),
            )
        }
    }
}
