package app.morphe.patches.linkex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.linkex.Constants.COMPATIBILITY_LINKEX

private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

internal object LinkexLicenseClientCheckLicenseFingerprint : Fingerprint(
    definingClass = PAIRIP_LICENSE_CLIENT,
    name = "checkLicense",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val pairIPBypassPatch =
    bytecodePatch(
        name = "Bypass PairIP License Check",
        description = "Bypasses Google Play Integrity / PairIP license check on launch.",
    ) {
        compatibleWith(COMPATIBILITY_LINKEX)

        execute {
            LinkexLicenseClientCheckLicenseFingerprint.methodOrNull?.addInstructions(
                0,
                """
                return-void
                """.trimIndent(),
            )
        }
    }
