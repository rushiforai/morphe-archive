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
val hideInstantsPatch =
    patch(
        name = "Hide Instants",
        description = "Hides Instants from DMs page.",
        default = false,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        dependsOn(
            overrideMobileConfigBooleanFlag(
                override = "71567::9" to false, // ig_studio_quick_snap_android::direct_variant_enabled
            ),
            overrideMobileConfigBooleanFlag(
                override = "71567::42" to false, // ig_studio_quick_snap_android::direct_variant_enabled_igid
            ),
        )
    }
