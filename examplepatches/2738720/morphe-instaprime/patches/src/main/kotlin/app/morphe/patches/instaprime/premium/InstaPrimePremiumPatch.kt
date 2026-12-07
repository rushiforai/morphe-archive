/*
 * Copyright (C) 2026 morphe-instaprime contributors
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.instaprime.core.arm64Availability
import app.morphe.patches.instaprime.core.instaPrimeCompatibility
import app.morphe.patches.instaprime.core.patchCore
import app.morphe.patches.instaprime.core.premiumEdits

private const val CORE_23 = "assets/fonts/roboto_core_23.ttf"

@Suppress("unused")
val instaPrimePremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks InstaPrime Premium locally (unlimited, shown as valid until 2099).",
) {
    compatibleWith(instaPrimeCompatibility())
    availability(arm64Availability())

    val enabled by booleanOption(
        key = "unlockPremium",
        default = true,
        title = "Unlock Premium",
        description = "Local unlimited Premium. Features the InstaPrime server validates stay locked.",
        required = false,
    )

    execute {
        if (enabled != true) return@execute
        patchCore(resourceFile(CORE_23), 23, premiumEdits())
    }
}
