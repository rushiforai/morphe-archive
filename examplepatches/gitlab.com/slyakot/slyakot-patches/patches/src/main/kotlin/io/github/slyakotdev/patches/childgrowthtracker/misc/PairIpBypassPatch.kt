package io.github.slyakotdev.patches.childgrowthtracker.misc

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Internal patch: makes the PairIP license check a no-op.
 *
 * Without this, the re-signed APK is rejected by the PairIP wrapper before the app starts.
 */
@Suppress("unused")
internal val pairIpBypassPatch = patch(
    description = "Disables the PairIP/Google Play license check so the re-signed APK can start.",
) {
    execute {
        PairIpCheckLicenseFingerprint.method.returnEarly()
    }
}
