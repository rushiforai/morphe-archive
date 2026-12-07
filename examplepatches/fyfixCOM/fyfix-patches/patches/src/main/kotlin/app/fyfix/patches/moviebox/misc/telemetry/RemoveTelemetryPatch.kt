/*
 * Copyright (C) 2026 fyfixCOM
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.telemetry

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val TELEMETRY_MARKER_ASSET = "assets/hx_remove_telemetry"

@Suppress("unused")
val removeTelemetryPatch = patch(
    name = "Remove telemetry",
    description = "Blocks the usage report and the client log upload, so MovieBox stops sending " +
        "playback, search and device reports to its statistics endpoints.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        resourceFile(TELEMETRY_MARKER_ASSET, copy = false).writeText("blocked")
    }
}
