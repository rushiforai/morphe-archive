package patches.universal.telemetry

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger

@Suppress("unused")
val blockCleverTapProfilesPatch = bytecodePatch(
    name = "Block CleverTap Profile Tracking",
    description = "Neutralizes user profile calls so identities are not stitched together.",
    default = false,
) {
    category("Telemetry")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val hit = blockSdkMethods(
            mapOf("Lcom/clevertap/android/sdk/CleverTapAPI;" to "CleverTap Profiles"),
            setOf(
    "identify", "setUserId", "setUserProperties", "setUserAttributes",
),
            setOf(
    "identify", "set", "setUserId", "setUserProperties", "onUserLogin",
    "profilePush", "setProfile", "increment",
)
        )
        val count = hit.values.sum()
        if (count > 0) logger.info("Block CleverTap profiles: neutralized $count method(s)")
        else logger.warning("Block CleverTap profiles: no matching SDK methods found. No changes applied.")
    }
}
