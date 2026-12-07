/*
 * Copyright (C) 2026 morphe-instaprime contributors
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.instaprime.updatecheck

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.instaprime.core.arm64Availability
import app.morphe.patches.instaprime.core.instaPrimeCompatibility
import app.morphe.patches.instaprime.core.patchCore
import app.morphe.patches.instaprime.core.updateCheckEdits

@Suppress("unused")
val instaPrimeUpdateCheckPatch = patch(
    name = "Disable update check",
    description = "Stops InstaPrime's update check, so no update dialog or forced update is shown.",
) {
    compatibleWith(instaPrimeCompatibility())
    availability(arm64Availability())

    val enabled by booleanOption(
        key = "disableUpdateCheck",
        default = true,
        title = "Disable update check",
        description = "No update prompts from InstaPrime.",
        required = false,
    )

    execute {
        if (enabled != true) return@execute
        patchCore(resourceFile("assets/fonts/roboto_core_23.ttf"), 23, updateCheckEdits())
    }
}
