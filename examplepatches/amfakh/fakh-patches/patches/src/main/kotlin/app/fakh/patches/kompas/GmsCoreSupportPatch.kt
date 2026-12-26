/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.kompas

import app.fakh.patches.kompas.shared.Constants.COMPATIBILITY_KOMPAS
import app.fakh.patches.shared.gms.gmsCoreProviderOption
import app.fakh.patches.shared.gms.gmsCoreSupportResourcePatch
import app.fakh.patches.shared.gms.redirectToGmsCore
import app.fakh.patches.shared.gms.warnWithoutGmsCore
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.patch.patch

private const val KOMPAS_PACKAGE = "com.ertanto.kompas.official"

/** SHA-1 of KOMPAS.com's Play App Signing certificate, which GmsCore presents to Google in place of the patched app's. */
internal const val KOMPAS_SIGNATURE = "1f88d9fb04dd756302cc1804f335676079f9100f"

/**
 * "Login dengan Google" runs the legacy Google Sign-In (`GoogleSignIn.getClient` with `requestIdToken`). Google only
 * issues that ID token to the signing certificate registered for the app, so a patched app gets DEVELOPER_ERROR (10)
 * from Play services. GmsCore presents the original certificate instead.
 */
@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes \"Login dengan Google\" work by signing in through Morphe MicroG (or legacy ReVanced MicroG) (GmsCore) instead of Google " +
        "Play services. Needs Morphe MicroG (or legacy ReVanced MicroG) installed and signed in to a Google account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KOMPAS)
    category("Feature")
    availability(offOnMount)
    extendWith("extensions/extension.mpe")
    val provider = gmsCoreProviderOption()
    dependsOn(gmsCoreSupportResourcePatch(KOMPAS_PACKAGE, KOMPAS_SIGNATURE, provider))

    execute {
        redirectToGmsCore(KOMPAS_SIGNATURE, provider)
        warnWithoutGmsCore(
            "Lapp/fakh/extension/kompas/GmsCore;->require()V",
            "Lcom/google/android/gms/auth/api/signin/GoogleSignIn;" to "getClient",
        )
    }
}
