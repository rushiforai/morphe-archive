/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.permanentnotification

import app.morphe.patcher.patch.patch
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.ijiami.editIjiamiPayload
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val PERMANENT_CONFIG = "Lcom/transsion/mpush/core/config/PermanentConfig;"

@Suppress("unused")
val hidePermanentNotificationPatch = patch(
    name = "Hide permanent notification",
    description = "Hides the permanent notification.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        editIjiamiPayload {
            method(PERMANENT_CONFIG, "getEnable").returnEarly(false)
        }
    }
}
