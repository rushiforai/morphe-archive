/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.airvisual

import app.fakh.patches.airvisual.shared.Constants.COMPATIBILITY_AIRVISUAL
import app.fakh.patches.shared.gms.gmsCoreProviderOption
import app.fakh.patches.shared.gms.gmsCoreSupportResourcePatch
import app.fakh.patches.shared.gms.redirectToGmsCore
import app.fakh.patches.shared.gms.warnWithoutGmsCore
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val AIRVISUAL_PACKAGE = "com.airvisual"

/** SHA-1 of the original AirVisual signing certificate. */
private const val AIRVISUAL_SIGNATURE = "25d7dbb299ab3806fcdd1af977eb98f16aef1cb2"

/** The app's R8-renamed Play services availability check. */
private val playServicesAvailabilityFingerprint = Fingerprint(
    definingClass = "Lgi2;",
    name = "b",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf("GooglePlayServicesUtil"),
)

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes \"Continue with Google\" work by signing in through Morphe MicroG (or legacy ReVanced MicroG) (GmsCore) instead of Google " +
        "Play services. Needs Morphe MicroG (or legacy ReVanced MicroG) installed and signed in to a Google account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AIRVISUAL)
    category("Feature")
    availability(offOnMount)
    extendWith("extensions/extension.mpe")
    val provider = gmsCoreProviderOption()
    dependsOn(gmsCoreSupportResourcePatch(AIRVISUAL_PACKAGE, AIRVISUAL_SIGNATURE, provider))

    execute {
        redirectToGmsCore(AIRVISUAL_SIGNATURE, provider, patchPlayServicesUtil = false)

        // Keep Credential Manager on the Play services provider supported by GmsCore.
        playServicesAvailabilityFingerprint.method.addInstructions(
            0,
            """
                move/from16 v0, p1
                const v1, 252400000
                if-ge v0, v1, :too_old
                const/4 v0, 0x0
                return v0
                :too_old
                const/4 v0, 0x2
                return v0
            """,
        )
        // Android 14+ otherwise selects the system provider before the manifest provider.
        Fingerprint(
            definingClass = "Lgw0;",
            name = "a",
            returnType = "Lsv0;",
            parameters = listOf("Lgw0;", "Ljava/lang/Object;"),
        ).method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Lgw0;->b()Lsv0;
                move-result-object v0
                return-object v0
            """,
        )
        warnWithoutGmsCore(
            "Lapp/fakh/extension/airvisual/GmsCore;->require()V",
            "Lcom/flavor/libraries/base/b;" to "b",
        )
    }
}
