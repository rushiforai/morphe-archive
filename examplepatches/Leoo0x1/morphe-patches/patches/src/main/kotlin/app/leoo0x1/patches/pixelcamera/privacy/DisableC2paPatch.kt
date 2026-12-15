package app.leoo0x1.patches.pixelcamera.privacy

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.leoo0x1.patches.pixelcamera.shared.mutableMethod
import app.leoo0x1.patches.pixelcamera.shared.stubReturnValue
import app.morphe.patcher.patch.patch

/**
 * Content Credentials (C2PA) is gated by `Lkpg.b(Ksv)`, the AND of the `camera.blanket`
 * and `camera.blanket_eligible` flags. When enabled, the app provisions a hardware-backed
 * key and requests C2PA certificates from `c2paregistration.pa.googleapis.com`, fetches
 * OCSP data and calls the timestamping service at `coretimestamping.pa.googleapis.com`.
 *
 * Forcing the gate to return false makes the C2PA client null and disables the entire
 * enrollment, timestamping and metadata provisioning path.
 */
@Suppress("unused")
val disableC2paPatch = patch(
    name = "Disable Content Credentials (C2PA)",
    description = "Forces Pixel Camera's C2PA Content Credentials feature gate off, so the " +
        "app no longer provisions hardware-backed keys, requests C2PA certificates or " +
        "timestamps from Google, or embeds Content Credentials metadata in captured media."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        // Lkpg.b(Ksv): return false, disabling the C2PA enrollment/timestamping path.
        mutableMethod("Lkpg;", "b", "Lksv;").stubReturnValue()
    }
}
