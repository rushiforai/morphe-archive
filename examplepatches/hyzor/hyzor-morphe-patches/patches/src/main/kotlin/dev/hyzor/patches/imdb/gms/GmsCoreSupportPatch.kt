/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.imdb.misc.extension.imdbExtensionPatch
import dev.hyzor.patches.imdb.shared.Constants.GMS_CORE_CHECK
import dev.hyzor.patches.imdb.shared.Constants.IMDB
import dev.hyzor.patches.imdb.shared.Constants.PACKAGE_NAME
import dev.hyzor.patches.imdb.shared.Constants.SIGNATURE
import dev.hyzor.patches.shared.gms.routePlayServicesToMicroG
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch

/**
 * Routes IMDb's Google Play services calls, Google sign-in and FCM push to Morphe MicroG
 * (`app.morphe.android.gms`). A Morphe-signed APK can't talk to real Play services because
 * the signature no longer matches Google's; Morphe MicroG answers Google with IMDb's original
 * package and certificate, which is what IMDb's Google sign-in client is registered for.
 *
 * The patch rewrites the manifest and the Play services strings in bytecode, tells
 * `GooglePlayServicesUtilLight` that services are available (return 0), and hooks
 * `IMDbApplication.onCreate` to warn once when Morphe MicroG is missing.
 */
@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes signing in with Google (and push notifications) work through Morphe MicroG instead of " +
        "Google Play services. A patched app can't use Play services, because it is no longer signed by " +
        "IMDb. Needs Morphe MicroG 8.0 or newer (app.morphe.android.gms) installed, with your Google account added to it; " +
        "without it the app says once that Morphe MicroG is missing.",
    default = true,
) {
    compatibleWith(IMDB)

    dependsOn(imdbExtensionPatch, spoofCertificateHeaderPatch)

    execute {
        routePlayServicesToMicroG(PACKAGE_NAME, SIGNATURE)

        // Tell the user when Morphe MicroG is missing.
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $GMS_CORE_CHECK->check(Landroid/content/Context;)V",
        )
    }
}
