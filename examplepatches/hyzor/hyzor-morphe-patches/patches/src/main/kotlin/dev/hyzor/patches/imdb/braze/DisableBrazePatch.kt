/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.braze

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.imdb.shared.Constants.IMDB
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly

/**
 * Stops the Braze (Appboy) marketing SDK from starting. The hook takes the app's own
 * "Braze not allowed" path (`UserPrivacy.isBrazeAllowed() -> false`), the same state as
 * declining it in the privacy choices. That also turns off Braze push notifications, so this
 * patch is off by default.
 */
@Suppress("unused")
val disableBrazePatch = patch(
    name = "Disable Braze",
    description = "Stops the Braze (Appboy) marketing SDK from starting. This also turns off Braze push " +
        "notifications (with Block tracking on, IMDb then sends no push notifications at all), content " +
        "cards and in-app messages, so it is off by default; turn it on only if you don't want Braze at all.",
    default = false,
) {
    compatibleWith(IMDB)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // Take the app's own "Braze not allowed" path, as when you decline it in the privacy choices.
        BrazeAllowedFingerprint.method.returnEarly(false)
    }
}
