/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.musicspeed.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.musicspeed.shared.MusicSpeedConstants.COMPATIBILITY_MUSIC_SPEED
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch

@Suppress("unused")
val musicSpeedProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features, removes ads, and bypasses PairIP integrity and virtualization in Music Speed Changer.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MUSIC_SPEED)
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        // Force AppPrefs.P() to always return true (Pro status active)
        MusicSpeedAppPrefsIsProFingerprint.method.returnEarly(true)
    }
}
