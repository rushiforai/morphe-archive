/*
 * Copyright (C) 2026 morphe-instaprime contributors
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.instaprime.ads

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.instaprime.core.adsEdits
import app.morphe.patches.instaprime.core.arm64Availability
import app.morphe.patches.instaprime.core.instaPrimeCompatibility
import app.morphe.patches.instaprime.core.patchCore

@Suppress("unused")
val instaPrimeAdsPatch = patch(
    name = "Disable ads",
    description = "Turns on InstaPrime's ad-free flag and skips the ad SDK initialiser. Third-party ad SDKs may still contact their servers.",
) {
    compatibleWith(instaPrimeCompatibility())
    availability(arm64Availability())

    val enabled by booleanOption(
        key = "disableAds",
        default = true,
        title = "Disable ads",
        description = "InstaPrime ad-free flag plus skipped ad SDK init. Known limitation: some ad SDK hosts stay reachable.",
        required = false,
    )

    execute {
        if (enabled != true) return@execute
        patchCore(resourceFile("assets/fonts/roboto_core_23.ttf"), 23, adsEdits())
    }
}
