package biz.kushan.ltkey.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import biz.kushan.ltkey.patches.shared.Constants.COMPATIBILITY_SMARTTHINGS

/**
 * Fixes device discovery crashing in the patched app on Samsung phones.
 *
 * During discovery, the UPnP/AllShare helper's `bindASF()` calls
 * `ServiceConnector.createServiceProvider(..., "com.samsung.android.allshare.media")`. It catches
 * only `SecurityException`/`IllegalStateException`. On a Samsung phone the re-signed app is denied
 * the hidden `com.sec.android.allshare.iface.Const.DEV_MODE` field, which surfaces as a
 * `NoSuchFieldError` — an `Error`, so it is NOT caught. It escapes `bindASF`, kills
 * `DiscoveryHandlerThread`, and every subsequent discovery (including OCF/SoftAP, which otherwise
 * finds the device) times out with "Could not find your device."
 *
 * AllShare/DLNA media discovery cannot work in a re-signed app anyway, and it is unrelated to the
 * OCF onboarding that writes the LocalThings OwnerPSK, so this patch no-ops `bindASF` (injects an
 * early `return-void`) in whichever UPnP helper the device uses. The crash can no longer happen and
 * OCF discovery completes. On non-Samsung phones AllShare is absent, so this is a harmless no-op.
 *
 * On by default: it only removes a code path that is already broken in a re-signed build, and it is
 * what lets device onboarding succeed in the patched app. Each helper is patched independently, so a
 * build missing one still gets the other; if neither matches, the patch simply does nothing.
 */
@Suppress("unused")
val discoveryCrashPatch = patch(
    name = "Fix device discovery on Samsung phones",
    description = "Stops device discovery from crashing in the patched app on Samsung phones. The " +
        "re-signed app is denied a Samsung AllShare framework field during discovery, which throws " +
        "an uncaught error and kills the discovery thread so no devices are found. This skips the " +
        "AllShare/DLNA bind (which can't work in a re-signed app regardless), letting OCF discovery " +
        "and onboarding complete. Harmless on non-Samsung phones.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SMARTTHINGS)

    execute {
        // No-op each UPnP helper's bindASF so the AllShare createServiceProvider call (which throws
        // an uncaught NoSuchFieldError on a re-signed Samsung build) is never reached. Guarded
        // per-helper: whichever helpers the build has get patched; a missing one can't abort the rest.
        for (fingerprint in listOf(GedUpnpBindAsfFingerprint, SepUpnpBindAsfFingerprint)) {
            try {
                fingerprint.method.addInstructions(0, "return-void")
            } catch (_: Throwable) {
                // Helper not present on this build — nothing to neutralize here.
            }
        }
    }
}
