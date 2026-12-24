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
        // 1. Force jy0.b() to return -1 (0xFFFFFFFF / 65535), activating all Ultimate Chill Pass & Lifetime subscription bitmask flags
        ChillWallpaperGetSubscriptionBitmaskFingerprint.method.returnEarly(-1)

        // 2. Force jy0.d() to return 31 (0x1F), activating all feature packs & pro options
        ChillWallpaperGetFeaturePackBitmaskFingerprint.method.returnEarly(31)
    }
}
