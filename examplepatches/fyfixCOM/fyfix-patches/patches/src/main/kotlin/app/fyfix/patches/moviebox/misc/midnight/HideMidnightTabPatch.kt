/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.midnight

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val HIDDEN_HOME_TABS_ASSET = "assets/hx_hidden_home_tabs"
private const val MIDNIGHT_TAB_CODE = "Midnight"

@Suppress("unused")
val hideMidnightTabPatch = patch(
    name = "Hide Midnight tab",
    description = "Removes the Midnight 18+ tab from the home screen.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        resourceFile(HIDDEN_HOME_TABS_ASSET, copy = false).writeText(MIDNIGHT_TAB_CODE)
    }
}
