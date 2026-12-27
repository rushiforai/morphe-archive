package com.nth.patches.chillwallpaper.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.chillwallpaper.shared.ChillWallpaperConstants.COMPATIBILITY_CHILL_WALLPAPER
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

@Suppress("unused")
val chillWallpaperPremiumPatch = patch(
    name = "Unlock Ultimate Chill Pass Permanent",
    description = "Permanently unlocks the Ultimate Chill Pass, lifetime subscription, and all premium wallpaper packs in Chill Wallpaper.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CHILL_WALLPAPER)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Force subscription bitmask evaluator to return -1 (activating all Ultimate Chill Pass & Lifetime subscription flags)
        ChillWallpaperGetSubscriptionBitmaskFingerprint.method.returnEarly(-1)

        // 2. Force feature pack bitmask evaluator to return 31 (activating all feature packs & pro options)
        ChillWallpaperGetFeaturePackBitmaskFingerprint.method.returnEarly(31)
    }
}
