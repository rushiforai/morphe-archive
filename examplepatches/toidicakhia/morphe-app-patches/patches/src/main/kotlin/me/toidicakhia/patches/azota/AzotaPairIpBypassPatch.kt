package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.bypassPairIpLicenseClient

/**
 * Internal dependency patch that stubs PairIP's `LicenseClient` checks so the
 * re-signed Azota Student APK launches without Play Licensing failures.
 */
internal val azotaPairIpBypassPatch = bytecodePatch {
    execute {
        bypassPairIpLicenseClient(includeLocalChecks = true, minRequired = 4)
    }
}
