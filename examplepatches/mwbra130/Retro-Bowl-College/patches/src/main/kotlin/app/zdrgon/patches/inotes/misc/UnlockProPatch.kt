package app.zdrgon.patches.inotes.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.inotes.shared.Constants.COMPATIBILITY_INOTES

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock PRO",
    description = "Unlocks iNotes PRO with no ads and unlimited Web Companion access, and shows PRO as active in the app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INOTES)

    execute {

        ProStateGetterFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        ProStateSetterFingerprint.method.addInstructions(
            0,
            "const/4 v3, 0x1"
        )
    }
}
