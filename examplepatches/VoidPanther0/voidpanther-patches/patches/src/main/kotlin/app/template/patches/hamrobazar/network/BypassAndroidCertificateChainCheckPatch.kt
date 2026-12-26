package app.template.patches.hamrobazar.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val bypassAndroidCertificateChainCheckPatch = patch(
    name = "Bypass Hamrobazar certificate chain checks",
    description = "Returns the original certificate chain from the app trust-manager wrapper so strict client-side chain checks do not reject connections. Server-side checks are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        AndroidTrustManagerCheckFingerprint.method.addInstructions(
            0,
            "return-object p2",
        )
    }
}
