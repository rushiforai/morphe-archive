/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.genius

import app.fakh.patches.genius.shared.Constants.COMPATIBILITY_GENIUS
import app.fakh.patches.shared.gms.gmsCoreProviderOption
import app.fakh.patches.shared.gms.gmsCoreSupportResourcePatch
import app.fakh.patches.shared.gms.redirectToGmsCore
import app.fakh.patches.shared.gms.warnWithoutGmsCore
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val GENIUS_PACKAGE = "com.genius.android"

/** SHA-1 of Genius's signing certificate, which GmsCore presents to Google in place of the patched app's. */
private const val GENIUS_SIGNATURE = "eb990e0420946ad044474abf9718d1a3ddcc03a7"

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes \"Sign in with Google\" work by signing in through Morphe MicroG (or legacy ReVanced MicroG) (GmsCore) instead of Google " +
        "Play services. Needs Morphe MicroG (or legacy ReVanced MicroG) installed and signed in to a Google account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GENIUS)
    category("Feature")
    availability(offOnMount)
    extendWith("extensions/extension.mpe")
    val provider = gmsCoreProviderOption()
    dependsOn(gmsCoreSupportResourcePatch(GENIUS_PACKAGE, GENIUS_SIGNATURE, provider))

    execute {
        redirectToGmsCore(GENIUS_SIGNATURE, provider)
        // On Android 14+ androidx.credentials picks the system Credential Manager, whose Google provider (real Play
        // services) rejects the patched app's certificate. The provider declared in the manifest is the Play services
        // one, which binds to the redirected GmsCore package, so it is returned first.
        mutableClassDefBy("Landroidx/credentials/CredentialProviderFactory;").methods.single {
            it.name == "getBestAvailableProvider" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }.addInstructions(
            0,
            """
                invoke-direct { p0 }, Landroidx/credentials/CredentialProviderFactory;->tryCreateClosedSourceProviderFromManifest()Landroidx/credentials/CredentialProvider;
                move-result-object v0
                return-object v0
            """,
        )
        warnWithoutGmsCore(
            "Lapp/fakh/extension/genius/GmsCore;->require()V",
            "Lcom/genius/android/core/coordinator/SessionCoordinator;" to "requestGoogleIdToken",
        )
    }
}
