/*
 * Copyright (C) 2026 morphe-instaprime contributors
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.instaprime.analytics

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.instaprime.core.analyticsCore0Edits
import app.morphe.patches.instaprime.core.analyticsCore1Edits
import app.morphe.patches.instaprime.core.arm64Availability
import app.morphe.patches.instaprime.core.crashReportEdits
import app.morphe.patches.instaprime.core.instaPrimeCompatibility
import app.morphe.patches.instaprime.core.patchCore

@Suppress("unused")
val instaPrimeAnalyticsPatch = patch(
    name = "Disable analytics and trackers",
    description = "Stops Instagram's analytics uploads and InstaPrime's crash reporting. Third-party SDK trackers are NOT covered yet.",
) {
    compatibleWith(instaPrimeCompatibility())
    availability(arm64Availability())

    val enabled by booleanOption(
        key = "disableAnalytics",
        default = true,
        title = "Disable analytics and trackers",
        description = "Blocks Instagram analytics uploads, scheduled upload, error reporter and InstaPrime crash reports.",
        required = false,
    )

    execute {
        if (enabled != true) return@execute
        patchCore(resourceFile("assets/fonts/roboto_core_0.ttf"), 0, analyticsCore0Edits())
        patchCore(resourceFile("assets/fonts/roboto_core_1.ttf"), 1, analyticsCore1Edits())
        patchCore(resourceFile("assets/fonts/roboto_core_23.ttf"), 23, crashReportEdits())
    }
}
