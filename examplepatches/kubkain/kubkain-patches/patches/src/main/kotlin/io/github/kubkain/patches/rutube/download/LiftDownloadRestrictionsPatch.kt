package io.github.kubkain.patches.rutube.download

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.kubkain.patches.rutube.shared.Constants.COMPATIBILITY_RUTUBE

@Suppress("unused")
val liftDownloadRestrictionsPatch = bytecodePatch(
    name = "Lift download restrictions",
    description = "Lets you download videos the app normally blocks, whether the " +
        "uploader turned downloads off or the clip runs past six hours.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_RUTUBE)

    execute {
        // Each check makes its decision locally and hands back a Boolean, so just
        // returning true is enough. Neither one talks to the server, and that is the
        // whole reason this works at all: the region gate on some clips looks like the
        // same kind of check but is not, because it is decided on the server and no
        // client-side edit touches it.
        //
        // Returning right away also skips the refusal message and the analytics event,
        // so nothing gets logged about a restriction being hit.
        listOf(
            DownloadAllowedByAuthorFingerprint,
            DownloadAllowedByDurationFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
        }
    }
}
