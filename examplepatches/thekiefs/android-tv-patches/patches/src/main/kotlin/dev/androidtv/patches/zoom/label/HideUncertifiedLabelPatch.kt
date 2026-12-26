package dev.androidtv.patches.zoom.label

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import dev.androidtv.patches.zoom.shared.Constants

/**
 * Hide the "UN-certified" label.
 *
 * Zoom shows a device status label ("UN-certified", "Beta", or "Test") on the main screen and in
 * meetings. Its visibility is controlled by `us.zoom.bizcommon.utils.i.o()`, which returns `true`
 * when the device is not in Zoom's product whitelist, is in the beta list, or is a test build.
 * Making that method return `false` hides the label views without changing the global vendor
 * whitelist or any other device detection logic.
 *
 * The patch is intentionally limited to Zoom for Home TV 6.7.0.9021 (version code 269). See
 * `docs/patches/zoom/hide-uncertified-label.md` for details.
 */
@Suppress("unused")
val hideUncertifiedLabelPatch = patch(
    name = "Hide UN-certified label",
    description = "Hides the \"UN-certified\" device status label on the main screen and in meetings.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        DeviceStatusLabelVisibilityFingerprint.method.returnEarly(false)
    }
}
