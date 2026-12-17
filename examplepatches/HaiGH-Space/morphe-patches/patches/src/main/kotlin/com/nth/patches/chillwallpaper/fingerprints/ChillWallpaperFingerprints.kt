package com.nth.patches.chillwallpaper.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Chill Wallpaper (com.chilllive.chillwallpaperproject) permanent Ultimate Chill Pass unlock.
 */

// 1. Matches jy0.b() -> int (Root-cause subscription & Ultimate Chill Pass bitmask evaluator)
internal object ChillWallpaperGetSubscriptionBitmaskFingerprint : Fingerprint(
    definingClass = "Ljy0;",
    name = "b",
    parameters = emptyList(),
    returnType = "I"
)

// 2. Matches jy0.d() -> int (Root-cause feature pack bitmask evaluator)
internal object ChillWallpaperGetFeaturePackBitmaskFingerprint : Fingerprint(
    definingClass = "Ljy0;",
    name = "d",
    parameters = emptyList(),
    returnType = "I"
)
