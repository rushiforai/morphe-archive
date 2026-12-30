/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.reels

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.patch.patch

/**
 * Reels comfort features (edge gestures, clean view, auto-scroll) are attached at runtime to the
 * visible Reels pager, so the only hook needed is the settings entry point.
 */
@Suppress("unused")
val reelsComfortPatch =
    patch(
        name = "Reels comfort",
        description = "Adds edge brightness/volume gestures, long-press clean view and auto-scroll to Reels. Enable in Vetra settings > Reels.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(settingsPatch)

        execute {
            enableSettings("reelsComfort")
        }
    }
