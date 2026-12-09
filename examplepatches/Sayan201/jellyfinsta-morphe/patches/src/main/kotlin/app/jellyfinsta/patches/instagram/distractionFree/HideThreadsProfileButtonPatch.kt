/*
 * Copyright (C) 2026 brosssh / Jellyfinsta <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.distractionFree

import app.jellyfinsta.patches.instagram.misc.mobileconfig.overrideMobileConfigBooleanFlag
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideThreadsProfileButtonPatch =
    patch(
        name = "Hide Threads profile button",
        description = "Hides the Threads button from the profile page action bar (top right of the profile page).",
        default = false,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        dependsOn(
            overrideMobileConfigBooleanFlag(
                override = "58467::20" to false, // ig_spain_growth::is_ig_to_p92_app_switcher_enabled_android
            ),
        )
    }
