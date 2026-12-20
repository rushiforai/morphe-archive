package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY

@Suppress("unused")
val htNctRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes cold and hot splash ads and in-app banner ads, including Facebook and mediation banners.",
    default = true
) {
    compatibleWith(HTNCT_COMPATIBILITY)

    execute {
        // Splash ad factories: callers keep the wrapper null and skip the ad.
        HtNctColdAdFactoryFingerprint.matchSingle().method.returnEarly()
        HtNctHotAdFactoryFingerprint.matchSingle().method.returnEarly()

        // Banner container: no banner is attached, loaded, or swapped in.
        HtNctBannerAttachFingerprint.matchSingle().method.returnEarly()
        HtNctBannerLoadFingerprint.matchSingle().method.returnEarly()
        HtNctBannerSwapFingerprint.matchSingle().method.returnEarly()
    }
}
