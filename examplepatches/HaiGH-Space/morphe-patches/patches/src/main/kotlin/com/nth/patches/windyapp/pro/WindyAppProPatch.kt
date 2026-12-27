/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.windyapp.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch
import com.nth.patches.windyapp.shared.WindyAppConstants.COMPATIBILITY_WINDYAPP

@Suppress("unused")
val windyAppProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features in Windy.app and bypasses PairIP integrity protection.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WINDYAPP)
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        // 1. Force UserProManager.isProBlocking() to return true
        UserProManagerIsProBlockingFingerprint.method.returnEarly(true)

        // 2. Force User.isPro() to return true
        UserIsProFingerprint.method.returnEarly(true)

        // 3. Force UserRolesMapper.a(List) to return role bitmask 7 (Pro | Windy500 | Fish-Premium)
        UserRolesMapperMapFingerprint.method.returnEarly(7)
    }
}
