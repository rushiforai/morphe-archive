package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockMixpanelPeoplePatch = bytecodePatch(
    name = "Block Mixpanel Profile Tracking",
    description = "Neutralizes user profile calls so identities are not stitched together.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/mixpanel/android/mpmetrics/MixpanelAPI\$People;" to "Mixpanel People"),
            setOf(
    "identify", "setUserId", "setUserProperties", "setUserAttributes",
),
            setOf(
    "identify", "set", "setUserId", "setUserProperties", "onUserLogin",
    "profilePush", "setProfile", "increment",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block Mixpanel People: neutralized $count method(s)")
        else logger.warning("Block Mixpanel People: no matching SDK methods found. No changes applied.")
    }
}
