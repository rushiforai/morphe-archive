package com.caltcoder.snapchat.location

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.shared.disableComponents
import com.caltcoder.snapchat.shared.removeUsesPermissions
import com.caltcoder.snapchat.snapResourcePatch

val disableLocationPatch = snapResourcePatch(
    name = "Disable location",
    description = "Hides your device location from Snapchat and revokes location permissions.",
    default = false,
) {
    dependsOn(featureFlagPatch("location"))

    execute {
        removeUsesPermissions(
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.ACCESS_BACKGROUND_LOCATION",
        )
        disableComponents(
            "LodaDaemonService",
            "LodaMainAppMailboxService",
            "GeofenceBroadcastReceiver",
        )
    }
}
