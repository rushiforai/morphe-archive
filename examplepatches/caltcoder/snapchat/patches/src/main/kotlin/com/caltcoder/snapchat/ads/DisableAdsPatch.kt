package com.caltcoder.snapchat.ads

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.shared.removeUsesPermissions
import com.caltcoder.snapchat.snapResourcePatch

val disableAdsPatch = snapResourcePatch(
    name = "Disable ads",
    description = "Blocks ads, sponsored stories, and telemetry, and strips the advertising ID permission.",
) {
    dependsOn(featureFlagPatch("ads"))

    execute {
        removeUsesPermissions("com.google.android.gms.permission.AD_ID")
    }
}
