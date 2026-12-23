/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.iontv

import app.fakh.patches.iontv.shared.Constants.COMPATIBILITY_IONTV
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * `IonApplication.onCreate` runs before `MainActivity` reads anything. The spoof goes in here so the original
 * certificate is in place before the app hashes it.
 */
private val applicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/ion/tv/IonApplication;",
    name = "onCreate",
    returnType = "V",
)

/**
 * `s3.a()` sends the first 16 hex digits of the signing certificate's SHA-256 to the server and `s3` also uses the
 * full digest as the HMAC key of each request, `MainActivity.initDrmProvisioningCheck` closes the app when the
 * digest is not one of two hardcoded values, and the native `getKeyPartA` that unlocks the playlist reads the
 * certificate too. A resigned build fails every one of them, which shows as "Connection Lost" and an empty list.
 *
 * The patch makes the app see its original certificate again through a reflective PackageManager proxy (see the
 * SignatureSpoof extension), so all four match what the server expects.
 */
@Suppress("unused")
val fixPlaylistLoadingPatch = patch(
    name = "Fix playlist loading",
    description = "Lets the channel list load in the patched app, instead of \"Connection Lost\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IONTV)
    category("Feature")
    availability(offOnMount)
    extendWith("extensions/extension.mpe")

    execute {
        applicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { }, Lapp/fakh/extension/iontv/SignatureSpoof;->install()V",
        )
    }
}
