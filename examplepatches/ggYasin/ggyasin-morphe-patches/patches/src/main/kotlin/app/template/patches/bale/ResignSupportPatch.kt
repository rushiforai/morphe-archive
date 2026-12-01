package app.template.patches.bale

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/** Required by every Bale patch: without it the re-signed app reports a wrong signature. */
internal val baleResignSupportPatch = bytecodePatch(
    description = "Lets Bale run when it is signed with a key other than the publisher's.",
) {
    execute {
        SignatureCheckFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return v0
            """,
        )
    }
}
