/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.featureflags

import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.newx.utils.setNewXFeatureFlag
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.morphe.patcher.patch.patch

@Suppress("unused")
val newXQualityOfLifeFeatureFlagsPatch =
    patch(
        name = "NewX: Enable quality-of-life feature flags",
        description = "Enables surviving X 12.51 quality-of-life flags (status injection opt-out, timeline snooze mode, prevent sleep while reading) and disables persistent bottom nav.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(featureFlagPatch)

        execute {
            setNewXFeatureFlag("android_x_lite_persistent_bottom_nav_enabled", enabled = false)
            setNewXFeatureFlag("android_home_timeline_status_injections_opt_out_setting_enabled", enabled = true)
            setNewXFeatureFlag("co_timeline_snooze_mode_enabled", enabled = true)
            setNewXFeatureFlag("android_prevent_sleep_reading_enabled", enabled = true)
        }
    }
